import axios from "axios";
import type { User, UserRequest, UserUpdateRequest, ChangePasswordRequest } from "../types/user";

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL ?? "/api/v1",
  headers: { "Content-Type": "application/json" },
});

export const userService = {
  findAll: (): Promise<User[]> =>
    api.get<User[]>("/users").then((r) => r.data),

  findById: (id: number): Promise<User> =>
    api.get<User>(`/users/${id}`).then((r) => r.data),

  create: (data: UserRequest): Promise<User> =>
    api.post<User>("/users", data).then((r) => r.data),

  update: (id: number, data: UserUpdateRequest): Promise<User> =>
    api.put<User>(`/users/${id}`, data).then((r) => r.data),

  changePassword: (id: number, data: ChangePasswordRequest): Promise<void> =>
    api.patch(`/users/${id}/password`, data).then(() => undefined),

  remove: (id: number): Promise<void> =>
    api.delete(`/users/${id}`).then(() => undefined),

  checkRut: (rut: number, excludeId?: number): Promise<boolean> =>
    api
      .get<{ exists: boolean }>(`/users/check/rut/${rut}`, { params: excludeId ? { excludeId } : undefined })
      .then((r) => r.data.exists),

  checkEmail: (email: string, excludeId?: number): Promise<boolean> =>
    api
      .get<{ exists: boolean }>("/users/check/email", { params: { email, ...(excludeId ? { excludeId } : {}) } })
      .then((r) => r.data.exists),
};
