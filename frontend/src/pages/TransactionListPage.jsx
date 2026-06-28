import { useEffect, useState, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';
import { listTransactions, searchTransactions } from '../api/transactionApi';
import TransactionTable from '../components/TransactionTable.jsx';
import SearchBar from '../components/SearchBar.jsx';
import Pagination from '../components/Pagination.jsx';
import EditDescriptionModal from '../components/EditDescriptionModal.jsx';

const PAGE_SIZE = 10;

export default function TransactionListPage() {
  const { logout } = useAuth();
  const navigate = useNavigate();

  const [page, setPage] = useState({ content: [], pageNumber: 0, totalPages: 0 });
  const [filters, setFilters] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [editingTxn, setEditingTxn] = useState(null);
  const [successMessage, setSuccessMessage] = useState('');
  const [sortDir, setSortDir] = useState('asc');

  const fetchPage = useCallback(async (pageNumber, activeFilters, activeSortDir) => {
    setLoading(true);
    setError('');
    try {
      const sort = `id,${activeSortDir}`;
      const data = activeFilters
        ? await searchTransactions({ ...activeFilters, page: pageNumber, size: PAGE_SIZE, sort })
        : await listTransactions({ page: pageNumber, size: PAGE_SIZE, sort });
      setPage(data);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load transactions.');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchPage(0, filters, sortDir);
  }, [filters, sortDir, fetchPage]);

  function handleSortToggle() {
    setSortDir((prev) => (prev === 'asc' ? 'desc' : 'asc'));
  }

  function handleSearch(newFilters) {
    setSuccessMessage('');
    setFilters(newFilters);
  }

  function handleResetSearch() {
    setSuccessMessage('');
    setFilters(null);
  }

  function handlePageChange(newPageNumber) {
    fetchPage(newPageNumber, filters, sortDir);
  }

  function handleLogout() {
    logout();
    navigate('/login');
  }

  function handleSaved(updatedTxn) {
    setEditingTxn(null);
    setSuccessMessage(`Transaction #${updatedTxn.id} updated successfully.`);
    setPage((prev) => ({
      ...prev,
      content: prev.content.map((t) => (t.id === updatedTxn.id ? updatedTxn : t)),
    }));
  }

  return (
    <div className="app-shell">
      <div className="top-bar">
        <h1>Transaction Management</h1>
        <button className="btn btn-secondary" onClick={handleLogout}>Log out</button>
      </div>

      <div className="page-container">
        <div className="card">
          <SearchBar onSearch={handleSearch} onReset={handleResetSearch} />

          {successMessage && <div className="success-banner">{successMessage}</div>}
          {error && <div className="error-banner">{error}</div>}

          {loading ? (
            <p className="muted">Loading...</p>
          ) : (
            <>
              <TransactionTable
                transactions={page.content}
                onEdit={setEditingTxn}
                sortDir={sortDir}
                onSortToggle={handleSortToggle}
              />
              <Pagination
                pageNumber={page.pageNumber}
                totalPages={page.totalPages}
                onPageChange={handlePageChange}
              />
            </>
          )}
        </div>
      </div>

      {editingTxn && (
        <EditDescriptionModal
          transaction={editingTxn}
          onClose={() => setEditingTxn(null)}
          onSaved={handleSaved}
        />
      )}
    </div>
  );
}