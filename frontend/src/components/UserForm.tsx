import { useState, useEffect } from "react";
import type { User, UserFormData, UserUpdateFormData } from "../types/user";
import { computeDv } from "../utils/rut";
import { userService } from "../services/userService";
import { useDebounceCheck } from "../hooks/useDebounceCheck";
import { MESSAGES } from "../constants/messages";

interface CreateProps {
  mode: "create";
  onSubmit: (data: UserFormData) => Promise<void>;
  onCancel: () => void;
}

interface EditProps {
  mode: "edit";
  initial: User;
  onSubmit: (data: UserUpdateFormData) => Promise<void>;
  onCancel: () => void;
  onChangePassword: () => void;
}

type Props = CreateProps | EditProps;

const EMPTY_CREATE: UserFormData = {
  nombres: "",
  apellidos: "",
  rut: 0,
  dv: "",
  fechaNacimiento: "",
  correoElectronico: "",
  contrasena: "",
};

export function UserForm(props: Props) {
  const isEdit = props.mode === "edit";
  const excludeId = isEdit ? (props as EditProps).initial.id : undefined;

  const [form, setForm] = useState(() =>
    isEdit
      ? { ...(props as EditProps).initial, contrasena: "" }
      : { ...EMPTY_CREATE }
  );
  const [rutError, setRutError] = useState("");
  const [confirmContrasena, setConfirmContrasena] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirm, setShowConfirm] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [serverError, setServerError] = useState("");

  const rutToCheck = form.rut >= 1000000 && form.rut <= 99999999 ? form.rut : null;
  const emailToCheck = /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.correoElectronico)
    ? form.correoElectronico
    : null;

  const { checking: checkingRut, exists: rutTaken } = useDebounceCheck(
    rutToCheck,
    (rut) => userService.checkRut(rut, excludeId)
  );

  const { checking: checkingEmail, exists: emailTaken } = useDebounceCheck(
    emailToCheck,
    (email) => userService.checkEmail(email, excludeId)
  );

  const blocked = rutTaken || emailTaken;

  const rutInRange = form.rut >= 1000000 && form.rut <= 99999999;
  const expectedDv = rutInRange ? computeDv(form.rut) : null;
  const dvMismatch =
    expectedDv !== null && form.dv.length === 1 && expectedDv.toLowerCase() !== form.dv.toLowerCase();
  const passwordMismatch =
    !isEdit && confirmContrasena.length > 0 && form.contrasena !== confirmContrasena;

  const hasErrors = blocked || dvMismatch || passwordMismatch;

  useEffect(() => {
    if (isEdit) {
      const initial = (props as EditProps).initial;
      setForm({ ...initial, contrasena: "" });
      setConfirmContrasena("");
      setServerError("");
    }
  }, [isEdit, (props as EditProps).initial]);

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    if (name === "rut") {
      const num = Number(value);
      if (num > 99999999) return;
      setForm((prev) => ({ ...prev, rut: num }));
    } else if (name === "dv") {
      setForm((prev) => ({ ...prev, dv: value.toUpperCase() }));
    } else if (name === "correoElectronico") {
      setForm((prev) => ({ ...prev, correoElectronico: value.toLowerCase() }));
    } else {
      setForm((prev) => ({ ...prev, [name]: value }));
    }
  };

  const validateRutRange = () => {
    setRutError(form.rut && !rutInRange ? MESSAGES.validation.rutDigits : "");
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (hasErrors) return;
    setSubmitting(true);
    setServerError("");
    try {
      if (isEdit) {
        const { contrasena: _, ...updateData } = form as UserFormData;
        await (props as EditProps).onSubmit(updateData);
      } else {
        await (props as CreateProps).onSubmit(form as UserFormData);
      }
    } catch (err: any) {
      const detail = err?.response?.data?.detail ?? MESSAGES.form.saveError;
      setServerError(detail);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <form onSubmit={handleSubmit} className="user-form">
      <h2>{isEdit ? MESSAGES.form.titleEdit : MESSAGES.form.titleCreate}</h2>

      {serverError && <p className="form-error">{serverError}</p>}

      {blocked && (
        <p className="form-warning">
          {rutTaken && emailTaken
            ? MESSAGES.validation.rutTakenWithEmail
            : rutTaken
            ? MESSAGES.validation.rutTaken
            : MESSAGES.validation.emailTaken}
        </p>
      )}

      <div className="form-row">
        <label>
          {MESSAGES.form.labels.nombres}
          <input name="nombres" value={form.nombres} onChange={handleChange} required maxLength={100} />
        </label>
        <label>
          {MESSAGES.form.labels.apellidos}
          <input name="apellidos" value={form.apellidos} onChange={handleChange} required maxLength={100} />
        </label>
      </div>

      <div className="form-row">
        <label>
          {MESSAGES.form.labels.rut}
          <input
            name="rut"
            type="number"
            value={form.rut || ""}
            onChange={handleChange}
            required
            min={1000000}
            max={99999999}
            onBlur={validateRutRange}
            className={rutTaken ? "input-invalid" : ""}
          />
          {rutError && <span className="field-error">{rutError}</span>}
          {!rutError && checkingRut && <span className="field-hint">{MESSAGES.validation.checking}</span>}
          {!rutError && rutTaken && <span className="field-error">{MESSAGES.validation.rutTakenShort}</span>}
        </label>
        <label>
          {MESSAGES.form.labels.dv}
          <input name="dv" value={form.dv} onChange={handleChange} required maxLength={1} pattern="[0-9Kk]" className={dvMismatch ? "input-invalid" : ""} />
          {dvMismatch && expectedDv && (
            <span className="field-error">{MESSAGES.validation.rutDvExpected(expectedDv)}</span>
          )}
        </label>
      </div>

      <div className="form-row">
        <label>
          {MESSAGES.form.labels.fechaNacimiento}
          <input name="fechaNacimiento" type="date" value={form.fechaNacimiento} onChange={handleChange} required max={new Date().toISOString().split("T")[0]} />
        </label>
        <label>
          {MESSAGES.form.labels.correoElectronico}
          <input
            name="correoElectronico"
            type="email"
            value={form.correoElectronico}
            onChange={handleChange}
            required
            className={emailTaken ? "input-invalid" : ""}
          />
          {checkingEmail && <span className="field-hint">{MESSAGES.validation.checking}</span>}
          {emailTaken && <span className="field-error">{MESSAGES.validation.emailTakenShort}</span>}
        </label>
      </div>

      {!isEdit && (
        <div className="form-row">
          <label>
            {MESSAGES.form.labels.contrasena}
            <div className="password-field">
              <input name="contrasena" type={showPassword ? "text" : "password"} value={form.contrasena} onChange={handleChange} required minLength={8} />
              <button type="button" className="password-toggle" onClick={() => setShowPassword((v) => !v)} aria-label={showPassword ? MESSAGES.accessibility.hidePassword : MESSAGES.accessibility.showPassword}>
                {showPassword ? <EyeOffIcon /> : <EyeIcon />}
              </button>
            </div>
          </label>
          <label>
            {MESSAGES.form.labels.confirmarContrasena}
            <div className="password-field">
              <input type={showConfirm ? "text" : "password"} value={confirmContrasena} onChange={(e) => setConfirmContrasena(e.target.value)} required minLength={8} className={passwordMismatch ? "input-invalid" : ""} />
              <button type="button" className="password-toggle" onClick={() => setShowConfirm((v) => !v)} aria-label={showConfirm ? MESSAGES.accessibility.hidePassword : MESSAGES.accessibility.showPassword}>
                {showConfirm ? <EyeOffIcon /> : <EyeIcon />}
              </button>
            </div>
            {passwordMismatch && <span className="field-error">{MESSAGES.validation.passwordMismatch}</span>}
          </label>
        </div>
      )}

      <div className="form-actions">
        {isEdit && (
          <button type="button" onClick={(props as EditProps).onChangePassword} className="btn-secondary btn-change-password">
            {MESSAGES.form.changePassword}
          </button>
        )}
        <div className="form-actions-right">
          <button type="button" onClick={props.onCancel} className="btn-secondary">{MESSAGES.form.cancel}</button>
          <button
            type="submit"
            disabled={submitting || hasErrors || checkingRut || checkingEmail}
            className="btn-primary"
          >
            {submitting ? MESSAGES.form.saving : MESSAGES.form.save}
          </button>
        </div>
      </div>
    </form>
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
