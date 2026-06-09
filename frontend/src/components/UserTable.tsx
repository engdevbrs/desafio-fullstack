import type { User } from "../types/user";
import { formatRut } from "../utils/rut";

interface Props {
  users: User[];
  onEdit: (user: User) => void;
  onDelete: (user: User) => void;
}

export function UserTable({ users, onEdit, onDelete }: Props) {
  if (users.length === 0) {
    return <p className="empty-state">No hay usuarios registrados.</p>;
  }

  return (
    <div className="table-wrapper">
      <table className="user-table">
        <thead>
          <tr>
            <th>Nombres</th>
            <th>Apellidos</th>
            <th>RUT</th>
            <th>Fecha de nacimiento</th>
            <th>Correo electrónico</th>
            <th>Acciones</th>
          </tr>
        </thead>
        <tbody>
          {users.map((user) => (
            <tr key={user.id}>
              <td>{user.nombres}</td>
              <td>{user.apellidos}</td>
              <td>{formatRut(user.rut, user.dv)}</td>
              <td>{user.fechaNacimiento}</td>
              <td>{user.correoElectronico}</td>
              <td className="actions">
                <button onClick={() => onEdit(user)} className="btn-edit">Editar</button>
                <button onClick={() => onDelete(user)} className="btn-delete">Eliminar</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
