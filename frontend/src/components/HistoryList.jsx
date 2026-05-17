function formatDate(value) {
  if (!value) {
    return '';
  }

  return new Intl.DateTimeFormat(undefined, {
    dateStyle: 'medium',
    timeStyle: 'short'
  }).format(new Date(value));
}

export default function HistoryList({ error, history, loading }) {
  return (
    <section id="history" className="history-section" aria-labelledby="history-title">
      <div className="section-heading">
        <h2 id="history-title">History</h2>
        <span>{loading ? 'Loading' : error ? 'Unavailable' : `${history.length} analyses`}</span>
      </div>

      {loading ? (
        <p className="empty-state">Loading history.</p>
      ) : error ? (
        <p className="empty-state">History unavailable.</p>
      ) : history.length === 0 ? (
        <p className="empty-state">No analyses yet.</p>
      ) : (
        <ol className="history-list">
          {history.map((item) => (
            <li className="history-item" key={item.id}>
              <div className="history-meta">
                <span>{formatDate(item.createdAt)}</span>
              </div>
              <h3>{item.question}</h3>
              <pre>{item.result}</pre>
            </li>
          ))}
        </ol>
      )}
    </section>
  );
}
