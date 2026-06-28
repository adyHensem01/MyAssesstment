import React, { useState } from 'react';
import { updateTransactionDescription } from '../api/transactionApi';


export default function EditDescriptionModal({ transaction, onClose, onSaved }) {
  const [description, setDescription] = useState(transaction.description);
  const [error, setError] = useState('');
  const [conflict, setConflict] = useState(false);
  const [saving, setSaving] = useState(false);

  async function handleSave() {
    setError('');
    setConflict(false);
    setSaving(true);
    try {
      const updated = await updateTransactionDescription(
        transaction.id,
        description,
        transaction.version
      );
      onSaved(updated);
    } catch (err) {
      if (err.response?.status === 409) {
        setConflict(true);
      } else {
        setError(err.response?.data?.message || 'Failed to save. Please try again.');
      }
    } finally {
      setSaving(false);
    }
  }

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-content" onClick={(e) => e.stopPropagation()}>
        <h3>Edit transaction #{transaction.id}</h3>
        <p className="muted">
          Account {transaction.accountNumber} &middot; Customer {transaction.customerId}
        </p>

        {conflict && (
          <div className="error-banner">
            This record was modified by another user since you opened it. Please close this
            dialog and refresh the list before trying again.
          </div>
        )}
        {error && <div className="error-banner">{error}</div>}

        <div className="field">
          <label htmlFor="edit-description">Description</label>
          <input
            id="edit-description"
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            disabled={conflict}
          />
        </div>

        <p className="muted">Editing on version {transaction.version}</p>

        <div className="modal-footer">
          <button className="btn btn-secondary" onClick={onClose}>Cancel</button>
          <button className="btn btn-primary" onClick={handleSave} disabled={saving || conflict}>
            {saving ? 'Saving...' : 'Save'}
          </button>
        </div>
      </div>
    </div>
  );
}
