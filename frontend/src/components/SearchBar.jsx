import React, { useState } from 'react';

export default function SearchBar({ onSearch, onReset }) {
  const [customerId, setCustomerId] = useState('');
  const [accountNumber, setAccountNumber] = useState('');
  const [description, setDescription] = useState('');

  function handleSubmit(e) {
    e.preventDefault();
    onSearch({ customerId, accountNumber, description });
  }

  function handleReset() {
    setCustomerId('');
    setAccountNumber('');
    setDescription('');
    onReset();
  }

  return (
    <form className="toolbar" onSubmit={handleSubmit}>
      <div className="field">
        <label htmlFor="customerId">Customer ID</label>
        <input
          id="customerId"
          placeholder="e.g. 222"
          value={customerId}
          onChange={(e) => setCustomerId(e.target.value)}
        />
      </div>
      <div className="field">
        <label htmlFor="accountNumber">Account number</label>
        <input
          id="accountNumber"
          placeholder="e.g. 8872838283"
          value={accountNumber}
          onChange={(e) => setAccountNumber(e.target.value)}
        />
      </div>
      <div className="field">
        <label htmlFor="description">Description contains</label>
        <input
          id="description"
          placeholder="e.g. FUND TRANSFER"
          value={description}
          onChange={(e) => setDescription(e.target.value)}
        />
      </div>
      <button className="btn btn-primary" type="submit">Search</button>
      <button className="btn btn-secondary" type="button" onClick={handleReset}>Clear</button>
    </form>
  );
}
