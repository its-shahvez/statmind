export default function ResultPanel({ loading, result }) {
  return (
    <section className="result-panel" aria-labelledby="result-title">
      <div className="section-heading">
        <h2 id="result-title">Result</h2>
      </div>
      <pre className="result-text">
        {loading ? 'Analyzing...' : result || 'No result yet.'}
      </pre>
    </section>
  );
}
