import { useState, useEffect, useCallback } from "react";
import { userService } from "../services/userService";
import type { User, UserRequest, UserUpdateRequest, ChangePasswordRequest } from "../types/user";

interface UseUsersState {
  users: User[];
  loading: boolean;
  error: string | null;
}

interface UseUsersActions {
  create: (data: UserRequest) => Promise<void>;
  update: (id: number, data: UserUpdateRequest) => Promise<void>;
  changePassword: (id: number, data: ChangePasswordRequest) => Promise<void>;
  remove: (id: number) => Promise<void>;
  refresh: () => void;
}

export function useUsers(): UseUsersState & UseUsersActions {
  const [users, setUsers] = useState<User[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(() => {
    setLoading(true);
    setError(null);
    userService
      .findAll()
      .then(setUsers)
      .catch(() => setError("No se pudo cargar la lista de usuarios"))
      .finally(() => setLoading(false));
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  const create = async (data: UserRequest) => {
    await userService.create(data);
    load();
  };

  const update = async (id: number, data: UserUpdateRequest) => {
    await userService.update(id, data);
    load();
  };

  const changePassword = async (id: number, data: ChangePasswordRequest) => {
    await userService.changePassword(id, data);
  };

  const remove = async (id: number) => {
    await userService.remove(id);
    load();
  };

  return { users, loading, error, create, update, changePassword, remove, refresh: load };
}
