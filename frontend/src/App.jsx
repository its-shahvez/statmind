import { useEffect, useState } from 'react';
import { analyzeCsv, getHistory } from './api.js';
import AnalyzerForm from './components/AnalyzerForm.jsx';
import HistoryList from './components/HistoryList.jsx';
import ResultPanel from './components/ResultPanel.jsx';

export default function App() {
  const [csvData, setCsvData] = useState('');
  const [fileName, setFileName] = useState('');
  const [question, setQuestion] = useState('');
  const [result, setResult] = useState('');
  const [history, setHistory] = useState([]);
  const [error, setError] = useState('');
  const [historyError, setHistoryError] = useState('');
  const [loading, setLoading] = useState(false);
  const [historyLoading, setHistoryLoading] = useState(true);

  useEffect(() => {
    refreshHistory();
  }, []);

  async function refreshHistory() {
    setHistoryLoading(true);
    setHistoryError('');
    try {
      const items = await getHistory();
      setHistory(items);
    } catch (err) {
      setHistoryError(err.message);
    } finally {
      setHistoryLoading(false);
    }
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError('');

    if (!csvData.trim()) {
      setError('Choose a CSV file first.');
      return;
    }

    if (!question.trim()) {
      setError('Enter an analysis question.');
      return;
    }

    setLoading(true);
    try {
      const analysis = await analyzeCsv({
        csvData,
        question
      });
      setResult(analysis.result);
      setHistory((current) => [analysis, ...current]);
      setHistoryError('');
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <main className="app-shell">
      <header className="site-header">
        <a className="brand" href="/" aria-label="StatMind home">
          StatMind
        </a>
        <nav className="nav-links" aria-label="Primary navigation">
          <a href="#analyze">Analyze</a>
          <a href="#history">History</a>
        </nav>
      </header>

      <section className="intro" aria-labelledby="intro-title">
        <h1 id="intro-title">AI Statistics Analyzer</h1>
      </section>

      <section className="workspace" aria-label="Analyzer workspace">
        <AnalyzerForm
          csvData={csvData}
          error={error}
          fileName={fileName}
          loading={loading}
          question={question}
          setCsvData={setCsvData}
          setError={setError}
          setFileName={setFileName}
          setQuestion={setQuestion}
          onSubmit={handleSubmit}
        />
        <ResultPanel loading={loading} result={result} />
      </section>

      <HistoryList error={historyError} history={history} loading={historyLoading} />
    </main>
  );
}
