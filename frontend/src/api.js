import axios from "axios";

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || "",
  headers: { "Content-Type": "application/json" },
});

export function errorMessage(error) {
  const data = error.response?.data;
  if (data?.details?.length) {
    return data.details.join(" | ");
  }
  return data?.message || error.message || "Request failed";
}

export const studentsApi = {
  list: (params) => api.get("/api/students", { params }).then((r) => r.data),
  get: (id) => api.get(`/api/students/${id}`).then((r) => r.data),
  create: (body) => api.post("/api/students", body).then((r) => r.data),
  update: (id, body) => api.put(`/api/students/${id}`, body).then((r) => r.data),
  remove: (id) => api.delete(`/api/students/${id}`),
};

export const companiesApi = {
  list: (params) => api.get("/api/companies", { params }).then((r) => r.data),
  create: (body) => api.post("/api/companies", body).then((r) => r.data),
  update: (id, body) => api.put(`/api/companies/${id}`, body).then((r) => r.data),
  remove: (id) => api.delete(`/api/companies/${id}`),
};

export const drivesApi = {
  list: (params) => api.get("/api/drives", { params }).then((r) => r.data),
  create: (body) => api.post("/api/drives", body).then((r) => r.data),
  update: (id, body) => api.put(`/api/drives/${id}`, body).then((r) => r.data),
  remove: (id) => api.delete(`/api/drives/${id}`),
};

export const applicationsApi = {
  list: (params) => api.get("/api/applications", { params }).then((r) => r.data),
  create: (body) => api.post("/api/applications", body).then((r) => r.data),
  updateStatus: (id, body) => api.put(`/api/applications/${id}/status`, body).then((r) => r.data),
  remove: (id) => api.delete(`/api/applications/${id}`),
};

export const dashboardApi = {
  stats: () => api.get("/api/dashboard/stats").then((r) => r.data),
};

export default api;
