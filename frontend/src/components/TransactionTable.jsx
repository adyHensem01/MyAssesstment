export default function TransactionTable({ transactions, onEdit, sortDir, onSortToggle }) {
  if (transactions.length === 0) {
    return <div className="empty-state">No transactions found.</div>;
  }

  return (
    <table>
      <thead>
        <tr>
          <th
            onClick={onSortToggle}
            style={{ cursor: 'pointer', userSelect: 'none', whiteSpace: 'nowrap' }}
          >
            ID {sortDir === 'asc' ? '▲' : '▼'}
          </th>
          <th>Account</th>
          <th>Customer</th>
          <th>Description</th>
          <th>Amount</th>
          <th>Date</th>
          <th>Time</th>
          <th></th>
        </tr>
      </thead>
      <tbody>
        {transactions.map((txn) => (
          <tr key={txn.id}>
            <td>{txn.id}</td>
            <td>{txn.accountNumber}</td>
            <td>{txn.customerId}</td>
            <td>{txn.description}</td>
            <td>{Number(txn.trxAmount).toLocaleString(undefined, { minimumFractionDigits: 2 })}</td>
            <td>{txn.trxDate}</td>
            <td>{txn.trxTime}</td>
            <td>
              <button className="btn btn-secondary" onClick={() => onEdit(txn)}>
                Edit
              </button>
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}