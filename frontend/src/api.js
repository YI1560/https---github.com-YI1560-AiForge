const API_BASE = import.meta.env.VITE_API_BASE ?? 'http://localhost:8080'

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE}${path}`, {
    headers: {
      'Content-Type': 'application/json',
      ...(options.headers ?? {})
    },
    ...options
  })

  const contentType = response.headers.get('content-type') ?? ''
  const body = contentType.includes('application/json')
    ? await response.json()
    : await response.text()

  if (!response.ok) {
    const message = typeof body === 'object' ? body?.message : body
    throw new Error(message || `Request failed: ${response.status}`)
  }

  return body
}

export function fetchOverview() {
  return request('/api/overview')
}

export function listProjects() {
  return request('/api/projects')
}

export function createProject(payload) {
  return request('/api/projects', {
    method: 'POST',
    body: JSON.stringify(payload)
  })
}

export function listRequirements(projectId) {
  return request(`/api/projects/${projectId}/requirements`)
}

export function ingestRequirement(projectId, payload) {
  return request(`/api/projects/${projectId}/requirements`, {
    method: 'POST',
    body: JSON.stringify(payload)
  })
}

export function listAgentRuns(projectId) {
  return request(`/api/projects/${projectId}/agent-runs`)
}

export function startAgentRun(projectId, payload) {
  return request(`/api/projects/${projectId}/agent-runs`, {
    method: 'POST',
    body: JSON.stringify(payload)
  })
}

export function listKnowledge(projectId) {
  return request(`/api/projects/${projectId}/knowledge`)
}

export function createKnowledge(projectId, payload) {
  return request(`/api/projects/${projectId}/knowledge`, {
    method: 'POST',
    body: JSON.stringify(payload)
  })
}

export function runSecurityScan(projectId, payload) {
  return request(`/api/projects/${projectId}/security/scan`, {
    method: 'POST',
    body: JSON.stringify(payload)
  })
}

export function listSecurityScans(projectId) {
  return request(`/api/projects/${projectId}/security/scans`)
}

export function createMigrationPlan(projectId, payload) {
  return request(`/api/projects/${projectId}/migration/plan`, {
    method: 'POST',
    body: JSON.stringify(payload)
  })
}

export function listMigrationPlans(projectId) {
  return request(`/api/projects/${projectId}/migration/plans`)
}
