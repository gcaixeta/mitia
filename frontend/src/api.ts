export type MessageRole = 'USER' | 'ASSISTANT'
export type TelosHorizon = 'SHORT' | 'LONG' | 'LIFE'
export type TelosStatus = 'ACTIVE' | 'ACHIEVED' | 'ABANDONED'

export interface VoyageDto {
  id: number
  title: string
  createdAt: string
}

export interface MessageDto {
  id: number
  role: MessageRole
  content: string
  createdAt: string
}

export interface TelosDto {
  id: number
  title: string
  description: string | null
  horizon: TelosHorizon
  status: TelosStatus
  createdAt: string
}

export interface TelosRequest {
  title: string
  description?: string | null
  horizon?: TelosHorizon
  status?: TelosStatus
}

export interface LogbookEntryDto {
  id: number
  voyageId: number
  original: string
  corrected: string
  explanation: string | null
  createdAt: string
}

export interface ProfileDto {
  name: string | null
  birthDate: string | null
  age: number | null
}

export interface ProfileRequest {
  name: string | null
  birthDate: string | null
}

export interface ChatDoneEvent {
  message: MessageDto
  logbookEntries: LogbookEntryDto[]
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const res = await fetch(`/api${path}`, {
    headers: { 'Content-Type': 'application/json' },
    ...init,
  })
  if (!res.ok) {
    throw new Error(`${init?.method ?? 'GET'} ${path} failed: ${res.status}`)
  }
  if (res.status === 204) return undefined as T
  return res.json() as Promise<T>
}

export const api = {
  listVoyages: () => request<VoyageDto[]>('/voyages'),
  createVoyage: (title?: string) =>
    request<VoyageDto>('/voyages', { method: 'POST', body: JSON.stringify({ title }) }),
  getMessages: (voyageId: number) => request<MessageDto[]>(`/voyages/${voyageId}/messages`),

  listTelos: () => request<TelosDto[]>('/telos'),
  createTelos: (body: TelosRequest) =>
    request<TelosDto>('/telos', { method: 'POST', body: JSON.stringify(body) }),
  updateTelos: (id: number, body: TelosRequest) =>
    request<TelosDto>(`/telos/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
  deleteTelos: (id: number) => request<void>(`/telos/${id}`, { method: 'DELETE' }),

  listLogbook: (voyageId?: number) =>
    request<LogbookEntryDto[]>(`/logbook${voyageId ? `?voyageId=${voyageId}` : ''}`),

  getProfile: () => request<ProfileDto>('/profile'),
  updateProfile: (body: ProfileRequest) =>
    request<ProfileDto>('/profile', { method: 'PUT', body: JSON.stringify(body) }),
}

export interface ChatStreamHandlers {
  onToken: (delta: string) => void
  onDone: (event: ChatDoneEvent) => void
  onError: (error: unknown) => void
}

export async function streamChat(voyageId: number, content: string, handlers: ChatStreamHandlers) {
  try {
    const res = await fetch(`/api/voyages/${voyageId}/messages`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ content }),
    })
    if (!res.ok || !res.body) {
      throw new Error(`Chat request failed: ${res.status}`)
    }
    const reader = res.body.getReader()
    const decoder = new TextDecoder()
    let buffer = ''
    while (true) {
      const { done, value } = await reader.read()
      if (done) break
      buffer += decoder.decode(value, { stream: true })
      let sep
      while ((sep = buffer.indexOf('\n\n')) !== -1) {
        const raw = buffer.slice(0, sep)
        buffer = buffer.slice(sep + 2)
        const { event, data } = parseEventBlock(raw)
        if (event === 'token') handlers.onToken(data)
        else if (event === 'done') handlers.onDone(JSON.parse(data) as ChatDoneEvent)
      }
    }
  } catch (error) {
    handlers.onError(error)
  }
}

function parseEventBlock(raw: string): { event: string; data: string } {
  let event = 'message'
  const dataLines: string[] = []
  for (const line of raw.split('\n')) {
    if (line.startsWith('event:')) event = line.slice('event:'.length).trim()
    else if (line.startsWith('data:')) dataLines.push(line.slice('data:'.length))
  }
  return { event, data: dataLines.join('\n') }
}
