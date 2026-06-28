import React from 'react';

export default function Pagination({ pageNumber, totalPages, onPageChange }) {
  if (totalPages <= 1) {
    return null;
  }

  return (
    <div className="pagination">
      <button
        className="btn btn-secondary"
        disabled={pageNumber === 0}
        onClick={() => onPageChange(pageNumber - 1)}
      >
        Previous
      </button>
      <span className="muted">
        Page {pageNumber + 1} of {totalPages}
      </span>
      <button
        className="btn btn-secondary"
        disabled={pageNumber + 1 >= totalPages}
        onClick={() => onPageChange(pageNumber + 1)}
      >
        Next
      </button>
    </div>
  );
}
