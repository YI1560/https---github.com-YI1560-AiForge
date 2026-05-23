<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import {
  createKnowledge,
  createMigrationPlan,
  createProject,
  fetchOverview,
  ingestRequirement,
  listAgentRuns,
  listKnowledge,
  listMigrationPlans,
  listProjects,
  listRequirements,
  listSecurityScans,
  runSecurityScan,
  startAgentRun
} from './api'

const overview = reactive({
  projectCount: 0,
  requirementCount: 0,
  knowledgeCount: 0,
  runCount: 0,
  securityFindingCount: 0
})

const projects = ref([])
const activeProjectId = ref('')
const requirements = ref([])
const latestPreview = ref(null)
const agentRuns = ref([])
const knowledgeDocs = ref([])
const securityScans = ref([])
const migrationPlans = ref([])

const notice = reactive({ type: '', text: '' })

const projectForm = reactive({
  name: '',
  description: '',
  owner: ''
})

const requirementForm = reactive({
  content: '',
  format: 'text'
})

const agentTaskType = ref('microservice_generation')

const dependencyInput = ref(
  'log4j:2.14.1\ncommons-collections:3.2.1\nstruts2-core:2.5.30'
)

const migrationForm = reactive({
  sourceStack: 'Struts + Java 8',
  targetStack: 'Spring Boot 3 + Java 17',
  summary: ''
})

const knowledgeForm = reactive({
  title: '',
  content: '',
  tags: ''
})

const hasProject = computed(() => Boolean(activeProjectId.value))
const activeProject = computed(() =>
  projects.value.find((project) => project.id === activeProjectId.value)
)

function setNotice(type, text) {
  notice.type = type
  notice.text = text
}

function clearNotice() {
  notice.type = ''
  notice.text = ''
}

async function refreshOverview() {
  const data = await fetchOverview()
  Object.assign(overview, data)
}

async function refreshProjects() {
  projects.value = await listProjects()
  if (!activeProjectId.value && projects.value.length > 0) {
    activeProjectId.value = projects.value[0].id
  }
}

async function refreshProjectData() {
  if (!hasProject.value) {
    requirements.value = []
    agentRuns.value = []
    knowledgeDocs.value = []
    securityScans.value = []
    migrationPlans.value = []
    latestPreview.value = null
    return
  }
  latestPreview.value = null
  const projectId = activeProjectId.value
  const [
    requirementsData,
    runsData,
    knowledgeData,
    scansData,
    plansData
  ] = await Promise.all([
    listRequirements(projectId),
    listAgentRuns(projectId),
    listKnowledge(projectId),
    listSecurityScans(projectId),
    listMigrationPlans(projectId)
  ])
  requirements.value = requirementsData
  agentRuns.value = runsData
  knowledgeDocs.value = knowledgeData
  securityScans.value = scansData
  migrationPlans.value = plansData
}

async function handleCreateProject() {
  clearNotice()
  try {
    const created = await createProject(projectForm)
    projects.value = [created, ...projects.value]
    activeProjectId.value = created.id
    projectForm.name = ''
    projectForm.description = ''
    projectForm.owner = ''
    await refreshProjectData()
    await refreshOverview()
    setNotice('success', '项目创建成功')
  } catch (error) {
    setNotice('error', error.message)
  }
}

async function handleIngestRequirement() {
  clearNotice()
  try {
    const response = await ingestRequirement(activeProjectId.value, requirementForm)
    requirements.value = [response.requirement, ...requirements.value]
    latestPreview.value = response.preview
    requirementForm.content = ''
    await refreshOverview()
    setNotice('success', '需求已解析并生成预览')
  } catch (error) {
    setNotice('error', error.message)
  }
}

async function handleRunAgent() {
  clearNotice()
  try {
    const run = await startAgentRun(activeProjectId.value, {
      taskType: agentTaskType.value,
      payload: {}
    })
    agentRuns.value = [run, ...agentRuns.value]
    await refreshOverview()
    setNotice('success', '代理任务已完成')
  } catch (error) {
    setNotice('error', error.message)
  }
}

function parseDependencies(input) {
  return input
    .split('\n')
    .map((line) => line.trim())
    .filter(Boolean)
    .map((line) => {
      const [name, version] = line.split(':')
      return {
        name: name.trim(),
        version: (version ?? '').trim()
      }
    })
}

async function handleSecurityScan() {
  clearNotice()
  try {
    const scan = await runSecurityScan(activeProjectId.value, {
      dependencies: parseDependencies(dependencyInput.value)
    })
    securityScans.value = [scan, ...securityScans.value]
    await refreshOverview()
    setNotice('success', '安全扫描完成')
  } catch (error) {
    setNotice('error', error.message)
  }
}

async function handleMigrationPlan() {
  clearNotice()
  try {
    const plan = await createMigrationPlan(activeProjectId.value, migrationForm)
    migrationPlans.value = [plan, ...migrationPlans.value]
    await refreshOverview()
    setNotice('success', '迁移计划已生成')
  } catch (error) {
    setNotice('error', error.message)
  }
}

async function handleAddKnowledge() {
  clearNotice()
  try {
    const tags = knowledgeForm.tags
      .split(',')
      .map((tag) => tag.trim())
      .filter(Boolean)
    const doc = await createKnowledge(activeProjectId.value, {
      title: knowledgeForm.title,
      content: knowledgeForm.content,
      tags
    })
    knowledgeDocs.value = [doc, ...knowledgeDocs.value]
    knowledgeForm.title = ''
    knowledgeForm.content = ''
    knowledgeForm.tags = ''
    await refreshOverview()
    setNotice('success', '知识已入库')
  } catch (error) {
    setNotice('error', error.message)
  }
}

async function handleSelectProject(event) {
  activeProjectId.value = event.target.value
  await refreshProjectData()
}

onMounted(async () => {
  try {
    await refreshOverview()
    await refreshProjects()
    await refreshProjectData()
  } catch (error) {
    setNotice('error', error.message)
  }
})
</script>

<template>
  <div class="app">
    <header class="header">
      <div>
        <p class="eyebrow">AI 生产力平台</p>
        <h1>企业级研发效能控制台</h1>
        <p class="subtitle">
          多智能体协作、质量门禁与安全扫描的一体化演示。
        </p>
      </div>
      <div class="project-switch">
        <label for="projectSelect">当前项目</label>
        <select id="projectSelect" :value="activeProjectId" @change="handleSelectProject">
          <option value="" disabled>请选择项目</option>
          <option v-for="project in projects" :key="project.id" :value="project.id">
            {{ project.name }}
          </option>
        </select>
        <p v-if="activeProject" class="project-meta">
          负责人：{{ activeProject.owner }} · 创建时间：{{ new Date(activeProject.createdAt).toLocaleString() }}
        </p>
      </div>
    </header>

    <section class="card">
      <h2>创建项目</h2>
      <form class="form" @submit.prevent="handleCreateProject">
        <input v-model="projectForm.name" placeholder="项目名称" required />
        <input v-model="projectForm.owner" placeholder="负责人" />
        <input v-model="projectForm.description" placeholder="项目简介" />
        <button type="submit">创建</button>
      </form>
    </section>

    <section v-if="notice.text" class="notice" :class="notice.type">
      {{ notice.text }}
    </section>

    <section class="grid">
      <div class="card metrics">
        <h2>平台概览</h2>
        <div class="metric-list">
          <div>
            <span class="metric-label">项目数</span>
            <span class="metric-value">{{ overview.projectCount }}</span>
          </div>
          <div>
            <span class="metric-label">需求条目</span>
            <span class="metric-value">{{ overview.requirementCount }}</span>
          </div>
          <div>
            <span class="metric-label">知识库文档</span>
            <span class="metric-value">{{ overview.knowledgeCount }}</span>
          </div>
          <div>
            <span class="metric-label">代理运行</span>
            <span class="metric-value">{{ overview.runCount }}</span>
          </div>
          <div>
            <span class="metric-label">安全风险</span>
            <span class="metric-value">{{ overview.securityFindingCount }}</span>
          </div>
        </div>
      </div>

      <div class="card">
        <h2>需求解析与生成预览</h2>
        <textarea
          v-model="requirementForm.content"
          :disabled="!hasProject"
          placeholder="输入需求内容，例如：电商系统需要订单、支付、库存等模块"
        ></textarea>
        <div class="actions">
          <select v-model="requirementForm.format" :disabled="!hasProject">
            <option value="text">文本</option>
            <option value="markdown">Markdown</option>
            <option value="doc">文档摘要</option>
          </select>
          <button @click="handleIngestRequirement" :disabled="!hasProject || !requirementForm.content">
            解析需求
          </button>
        </div>
        <div v-if="latestPreview" class="preview">
          <h3>生成预览</h3>
          <p>建议微服务：{{ latestPreview.microservices.join('、') }}</p>
          <p>产出物：{{ latestPreview.artifacts.join('、') }}</p>
          <p>质量门禁：{{ latestPreview.qualityGates.join('、') }}</p>
        </div>
        <div class="list">
          <h3>需求列表</h3>
          <p v-if="requirements.length === 0">暂无需求记录</p>
          <ul v-else>
            <li v-for="item in requirements" :key="item.id">
              {{ item.content }}
            </li>
          </ul>
        </div>
      </div>

      <div class="card">
        <h2>多智能体执行</h2>
        <div class="actions">
          <select v-model="agentTaskType" :disabled="!hasProject">
            <option value="microservice_generation">微服务生成</option>
            <option value="security_scan">安全扫描</option>
            <option value="migration_plan">迁移规划</option>
            <option value="quality_gate">质量门禁</option>
          </select>
          <button @click="handleRunAgent" :disabled="!hasProject">触发执行</button>
        </div>
        <div class="list">
          <p v-if="agentRuns.length === 0">暂无运行记录</p>
          <ul v-else>
            <li v-for="run in agentRuns" :key="run.id">
              <strong>{{ run.taskType }}</strong> · {{ run.status }} · {{ run.outputSummary }}
            </li>
          </ul>
        </div>
      </div>

      <div class="card">
        <h2>依赖安全扫描</h2>
        <textarea
          v-model="dependencyInput"
          :disabled="!hasProject"
          placeholder="每行一个依赖，如 log4j:2.14.1"
        ></textarea>
        <button class="full" @click="handleSecurityScan" :disabled="!hasProject">
          执行扫描
        </button>
        <div class="list" v-if="securityScans.length > 0">
          <h3>最新扫描</h3>
          <p>总体风险：{{ securityScans[0].overallRisk }}</p>
          <ul>
            <li v-for="finding in securityScans[0].findings" :key="finding.id">
              {{ finding.dependencyName }} · {{ finding.cve }} · {{ finding.severity }}
            </li>
          </ul>
        </div>
      </div>

      <div class="card">
        <h2>遗留系统迁移规划</h2>
        <div class="form">
          <input v-model="migrationForm.sourceStack" :disabled="!hasProject" placeholder="源系统技术栈" />
          <input v-model="migrationForm.targetStack" :disabled="!hasProject" placeholder="目标技术栈" />
          <input v-model="migrationForm.summary" :disabled="!hasProject" placeholder="风险或补充说明（可选）" />
        </div>
        <button class="full" @click="handleMigrationPlan" :disabled="!hasProject">
          生成计划
        </button>
        <div class="list" v-if="migrationPlans.length > 0">
          <h3>最新计划</h3>
          <p>{{ migrationPlans[0].sourceStack }} → {{ migrationPlans[0].targetStack }}</p>
          <p>步骤：{{ migrationPlans[0].steps.join('、') }}</p>
          <p>风险：{{ migrationPlans[0].risks.join('、') }}</p>
        </div>
      </div>

      <div class="card">
        <h2>知识库沉淀</h2>
        <div class="form">
          <input v-model="knowledgeForm.title" :disabled="!hasProject" placeholder="文档标题" />
          <textarea
            v-model="knowledgeForm.content"
            :disabled="!hasProject"
            placeholder="输入架构说明、设计规范或经验总结"
          ></textarea>
          <input v-model="knowledgeForm.tags" :disabled="!hasProject" placeholder="标签（逗号分隔）" />
        </div>
        <button class="full" @click="handleAddKnowledge" :disabled="!hasProject">
          入库
        </button>
        <div class="list">
          <p v-if="knowledgeDocs.length === 0">暂无知识文档</p>
          <ul v-else>
            <li v-for="doc in knowledgeDocs" :key="doc.id">
              {{ doc.title }} · {{ doc.tags.join('、') || '无标签' }}
            </li>
          </ul>
        </div>
      </div>
    </section>
  </div>
</template>
