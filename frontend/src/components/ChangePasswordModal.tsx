import { useState } from "react";
import type { ChangePasswordRequest } from "../types/user";
import { MESSAGES } from "../constants/messages";

interface Props {
  onSubmit: (data: ChangePasswordRequest) => Promise<void>;
  onCancel: () => void;
}

export function ChangePasswordModal({ onSubmit, onCancel }: Props) {
  const [contrasena, setContrasena] = useState("");
  const [confirmar, setConfirmar] = useState("");
  const [showNew, setShowNew] = useState(false);
  const [showConfirm, setShowConfirm] = useState(false);
  const [confirmError, setConfirmError] = useState("");
  const [serverError, setServerError] = useState("");
  const [submitting, setSubmitting] = useState(false);

  const validateConfirm = () => {
    if (confirmar && contrasena !== confirmar) {
      setConfirmError(MESSAGES.validation.passwordMismatch);
      return false;
    }
    setConfirmError("");
    return true;
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!validateConfirm()) return;
    setSubmitting(true);
    setServerError("");
    try {
      await onSubmit({ contrasena });
    } catch (err: any) {
      const detail = err?.response?.data?.detail ?? MESSAGES.password.changeError;
      setServerError(detail);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="dialog-overlay">
      <div className="dialog dialog--form">
        <h2 className="dialog-title">{MESSAGES.password.title}</h2>

        {serverError && <p className="form-error">{serverError}</p>}

        <form onSubmit={handleSubmit}>
          <label>
            {MESSAGES.password.newPassword}
            <div className="password-field">
              <input
                type={showNew ? "text" : "password"}
                value={contrasena}
                onChange={(e) => setContrasena(e.target.value)}
                required
                minLength={8}
                autoFocus
              />
              <button type="button" className="password-toggle" onClick={() => setShowNew((v) => !v)} aria-label={MESSAGES.password.showAriaLabel}>
                {showNew ? <EyeOffIcon /> : <EyeIcon />}
              </button>
            </div>
          </label>

          <label>
            {MESSAGES.password.confirmPassword}
            <div className="password-field">
              <input
                type={showConfirm ? "text" : "password"}
                value={confirmar}
                onChange={(e) => setConfirmar(e.target.value)}
                required
                minLength={8}
                onBlur={validateConfirm}
              />
              <button type="button" className="password-toggle" onClick={() => setShowConfirm((v) => !v)} aria-label={MESSAGES.password.showAriaLabel}>
                {showConfirm ? <EyeOffIcon /> : <EyeIcon />}
              </button>
            </div>
            {confirmError && <span className="field-error">{confirmError}</span>}
          </label>

          <div className="form-actions">
            <button type="button" onClick={onCancel} className="btn-secondary">{MESSAGES.password.cancel}</button>
            <button type="submit" disabled={submitting} className="btn-primary">
              {submitting ? MESSAGES.password.saving : MESSAGES.password.submit}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}

function EyeIcon() {
  return (
    <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z" />
      <circle cx="12" cy="12" r="3" />
    </svg>
  );
}

function EyeOffIcon() {
  return (
    <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M17.94 17.94A10.07 10.07 0 0112 20c-7 0-11-8-11-8a18.45 18.45 0 015.06-5.94" />
      <path d="M9.9 4.24A9.12 9.12 0 0112 4c7 0 11 8 11 8a18.5 18.5 0 01-2.16 3.19" />
      <line x1="1" y1="1" x2="23" y2="23" />
    </svg>
  );
}
