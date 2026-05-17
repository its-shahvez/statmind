export default function AnalyzerForm({
  csvData,
  error,
  fileName,
  loading,
  question,
  setCsvData,
  setError,
  setFileName,
  setQuestion,
  onSubmit
}) {
  async function handleFileChange(event) {
    const file = event.target.files?.[0];
    if (!file) {
      return;
    }

    if (!file.name.toLowerCase().endsWith('.csv')) {
      setError('Only CSV files are accepted.');
      setCsvData('');
      setFileName('');
      return;
    }

    try {
      const text = await file.text();
      setCsvData(text);
      setFileName(file.name);
      setError('');
    } catch {
      setError('Could not read the selected file.');
    }
  }

  return (
    <form id="analyze" className="analysis-form" onSubmit={onSubmit}>
      <div className="form-row">
        <span className="field-label">CSV</span>
        <input
          id="csv-file"
          className="file-input"
          type="file"
          accept=".csv,text/csv"
          onChange={handleFileChange}
        />
        <label className="button secondary-button" htmlFor="csv-file">
          Choose file
        </label>
        <span className="file-name">{fileName || 'No file selected'}</span>
      </div>

      <label className="form-row stacked" htmlFor="question">
        <span className="field-label">What do you want to analyze?</span>
        <textarea
          id="question"
          className="text-input"
          rows="5"
          value={question}
          onChange={(event) => setQuestion(event.target.value)}
          placeholder="Find trends, correlations, outliers, summaries..."
        />
      </label>

      {csvData ? (
        <div className="csv-meta" aria-live="polite">
          {csvData.split(/\r\n|\r|\n/).filter(Boolean).length} rows loaded
        </div>
      ) : null}

      {error ? (
        <div className="status-message" role="alert">
          {error}
        </div>
      ) : null}

      <button className="button primary-button" type="submit" disabled={loading}>
        {loading ? 'Analyzing' : 'Analyze'}
      </button>
    </form>
  );
}
