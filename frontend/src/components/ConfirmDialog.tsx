import { MESSAGES } from "../constants/messages";

interface Props {
  message: string;
  onConfirm: () => void;
  onCancel: () => void;
}

export function ConfirmDialog({ message, onConfirm, onCancel }: Props) {
  return (
    <div className="dialog-overlay">
      <div className="dialog">
        <p className="dialog-title">{message}</p>
        <p className="dialog-warning">{MESSAGES.confirmDialog.deleteWarning}</p>
        <div className="form-actions">
          <button onClick={onCancel} className="btn-secondary">{MESSAGES.confirmDialog.cancel}</button>
          <button onClick={onConfirm} className="btn-danger">{MESSAGES.confirmDialog.confirm}</button>
        </div>
      </div>
    </div>
  );
}
