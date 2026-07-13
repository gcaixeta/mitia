import { useEffect, useRef, useState, type FormEvent } from 'react'
import { useParams } from 'react-router-dom'
import { api, streamChat, type LogbookEntryDto, type MessageDto, type MessageRole } from '../api'

interface ChatBubble {
  key: string
  role: MessageRole
  content: string
  streaming?: boolean
  corrections?: LogbookEntryDto[]
}

export default function Voyage() {
  const { id } = useParams()
  const voyageId = Number(id)

  const [bubbles, setBubbles] = useState<ChatBubble[]>([])
  const [loading, setLoading] = useState(true)
  const [draft, setDraft] = useState('')
  const [sending, setSending] = useState(false)
  const scrollRef = useRef<HTMLDivElement>(null)

  useEffect(() => {
    setLoading(true)
    api.getMessages(voyageId).then((messages) => {
      setBubbles(messages.map(fromMessageDto))
      setLoading(false)
    })
  }, [voyageId])

  useEffect(() => {
    scrollRef.current?.scrollTo({ top: scrollRef.current.scrollHeight })
  }, [bubbles])

  async function handleSend(e: FormEvent) {
    e.preventDefault()
    const content = draft.trim()
    if (!content || sending) return

    setSending(true)
    setDraft('')

    const userKey = `local-user-${Date.now()}`
    const assistantKey = `local-assistant-${Date.now()}`

    setBubbles((prev) => [
      ...prev,
      { key: userKey, role: 'USER', content },
      { key: assistantKey, role: 'ASSISTANT', content: '', streaming: true },
    ])

    await streamChat(voyageId, content, {
      onToken: (delta) => {
        setBubbles((prev) =>
          prev.map((b) => (b.key === assistantKey ? { ...b, content: b.content + delta } : b)),
        )
      },
      onDone: (event) => {
        setBubbles((prev) =>
          prev.map((b) =>
            b.key === assistantKey
              ? {
                  key: `message-${event.message.id}`,
                  role: event.message.role,
                  content: event.message.content,
                  corrections: event.logbookEntries,
                }
              : b,
          ),
        )
        setSending(false)
      },
      onError: () => {
        setBubbles((prev) =>
          prev.map((b) =>
            b.key === assistantKey
              ? { ...b, content: b.content || 'The wind failed — this reply could not reach shore.', streaming: false }
              : b,
          ),
        )
        setSending(false)
      },
    })
  }

  if (loading) return <p>Unfurling the sails…</p>

  return (
    <div className="page">
      <h1>Voyage #{voyageId}</h1>
      <div className="chat card">
        <div className="chat-messages" ref={scrollRef}>
          {bubbles.length === 0 && <p className="muted">The sea is quiet. Say what's on your mind.</p>}
          {bubbles.map((b) => (
            <div key={b.key}>
              <div className={`bubble-row ${b.role.toLowerCase()}`}>
                <div className="bubble">{b.content || (b.streaming ? '…' : '')}</div>
              </div>
              {b.corrections && b.corrections.length > 0 && (
                <div className="corrections">
                  {b.corrections.map((c) => (
                    <div className="correction-card" key={c.id}>
                      <div className="original">{c.original}</div>
                      <div className="corrected">{c.corrected}</div>
                      {c.explanation && <div className="explanation">{c.explanation}</div>}
                    </div>
                  ))}
                </div>
              )}
            </div>
          ))}
        </div>
        <form className="chat-input-row" onSubmit={handleSend}>
          <textarea
            value={draft}
            onChange={(e) => setDraft(e.target.value)}
            placeholder="Speak your mind…"
            rows={2}
            onKeyDown={(e) => {
              if (e.key === 'Enter' && !e.shiftKey) {
                e.preventDefault()
                handleSend(e)
              }
            }}
          />
          <button className="btn" type="submit" disabled={sending || !draft.trim()}>
            {sending ? 'Sending…' : 'Send'}
          </button>
        </form>
      </div>
    </div>
  )
}

function fromMessageDto(m: MessageDto): ChatBubble {
  return { key: `message-${m.id}`, role: m.role, content: m.content }
}
