import { useState } from "react";
import { useUsers } from "./hooks/useUsers";
import { useToast } from "./hooks/useToast";
import { UserTable } from "./components/UserTable";
import { UserForm } from "./components/UserForm";
import { ConfirmDialog } from "./components/ConfirmDialog";
import { ChangePasswordModal } from "./components/ChangePasswordModal";
import { ToastContainer } from "./components/ToastContainer";
import type { User, UserFormData, UserUpdateFormData, ChangePasswordRequest } from "./types/user";
import { MESSAGES } from "./constants/messages";
import "./styles.css";

type View = "list" | "create" | "edit";

export default function App() {
  const { users, loading, error, create, update, changePassword, remove } = useUsers();
  const { toasts, show, dismiss } = useToast();
  const [view, setView] = useState<View>("list");
  const [selected, setSelected] = useState<User | null>(null);
  const [toDelete, setToDelete] = useState<User | null>(null);
  const [changingPasswordFor, setChangingPasswordFor] = useState<User | null>(null);

  const handleEdit = (user: User) => {
    setSelected(user);
    setView("edit");
  };

  const handleCreate = async (data: UserFormData) => {
    await create(data);
    show(MESSAGES.toast.userCreated);
    setView("list");
  };

  const handleUpdate = async (data: UserUpdateFormData) => {
    await update(selected!.id, data);
    show(MESSAGES.toast.userUpdated);
    setView("list");
    setSelected(null);
  };

  const handleChangePassword = async (data: ChangePasswordRequest) => {
    await changePassword(changingPasswordFor!.id, data);
    show(MESSAGES.toast.passwordChanged);
    setChangingPasswordFor(null);
  };

  const handleConfirmDelete = async () => {
    if (toDelete) {
      try {
        await remove(toDelete.id);
        show(MESSAGES.toast.userDeleted(toDelete.nombres, toDelete.apellidos));
      } catch {
        show(MESSAGES.toast.userDeleteError, "error");
      } finally {
        setToDelete(null);
      }
    }
  };

  return (
    <div className="container">
      <header className="app-header">
        <h1>{MESSAGES.app.title}</h1>
        {view === "list" && (
          <button onClick={() => setView("create")} className="btn-primary">
            {MESSAGES.app.newUser}
          </button>
        )}
      </header>

      <main>
        {view === "create" && (
          <UserForm
            mode="create"
            onSubmit={handleCreate}
            onCancel={() => setView("list")}
          />
        )}

        {view === "edit" && selected && (
          <UserForm
            mode="edit"
            initial={selected}
            onSubmit={handleUpdate}
            onCancel={() => { setView("list"); setSelected(null); }}
            onChangePassword={() => setChangingPasswordFor(selected)}
          />
        )}

        {view === "list" && (
          <>
            {loading && <p className="loading">{MESSAGES.app.loading}</p>}
            {error && <p className="form-error">{error}</p>}
            {!loading && !error && (
              <UserTable
                users={users}
                onEdit={handleEdit}
                onDelete={setToDelete}
              />
            )}
          </>
        )}
      </main>

      {toDelete && (
        <ConfirmDialog
          message={MESSAGES.confirmDialog.deleteTitle(toDelete.nombres, toDelete.apellidos)}
          onConfirm={handleConfirmDelete}
          onCancel={() => setToDelete(null)}
        />
      )}

      {changingPasswordFor && (
        <ChangePasswordModal
          onSubmit={handleChangePassword}
          onCancel={() => setChangingPasswordFor(null)}
        />
      )}

      <ToastContainer toasts={toasts} onDismiss={dismiss} />
    </div>
  );
}
