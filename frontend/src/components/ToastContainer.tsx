import type { ToastType } from "../hooks/useToast";

interface Toast {
  id: number;
  message: string;
  type: ToastType;
}

interface Props {
  toasts: Toast[];
  onDismiss: (id: number) => void;
}

export function ToastContainer({ toasts, onDismiss }: Props) {
  if (toasts.length === 0) return null;

  return (
    <div className="toast-container">
      {toasts.map((toast) => (
        <div key={toast.id} className={`toast toast--${toast.type}`}>
          <span>{toast.message}</span>
          <button className="toast-close" onClick={() => onDismiss(toast.id)} aria-label="Cerrar">✕</button>
        </div>
      ))}
    </div>
  );
}
