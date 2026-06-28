import axiosClient from './axiosClient';

export function listTransactions({ page = 0, size = 20, sort = 'trxDate,desc' }) {
  return axiosClient
    .get('/transactions', { params: { page, size, sort } })
    .then((res) => res.data);
}

export function searchTransactions({ customerId, accountNumber, description, page = 0, size = 20, sort = 'trxDate,desc' }) {
  return axiosClient
    .get('/transactions/search', {
      params: { customerId, accountNumber, description, page, size, sort },
    })
    .then((res) => res.data);
}

export function getTransaction(id) {
  return axiosClient.get(`/transactions/${id}`).then((res) => res.data);
}

export function updateTransactionDescription(id, description, version) {
  return axiosClient
    .put(`/transactions/${id}`, { description, version })
    .then((res) => res.data);
}
