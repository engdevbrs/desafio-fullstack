export const MESSAGES = {
  app: {
    title: "Gestión de Usuarios",
    newUser: "Nuevo usuario",
    loading: "Cargando...",
  },

  toast: {
    userCreated: "Usuario creado correctamente",
    userUpdated: "Usuario actualizado correctamente",
    userDeleted: (nombres: string, apellidos: string) =>
      `${nombres} ${apellidos} eliminado`,
    userDeleteError: "No se pudo eliminar el usuario",
    passwordChanged: "Contraseña actualizada correctamente",
  },

  form: {
    titleCreate: "Nuevo usuario",
    titleEdit: "Editar usuario",
    saveError: "Error al guardar el usuario",
    saving: "Guardando...",
    save: "Guardar",
    cancel: "Cancelar",
    changePassword: "Cambiar contraseña",
    labels: {
      nombres: "Nombres",
      apellidos: "Apellidos",
      rut: "RUT",
      dv: "Dígito verificador",
      fechaNacimiento: "Fecha de nacimiento",
      correoElectronico: "Correo electrónico",
      contrasena: "Contraseña",
      confirmarContrasena: "Confirmar contraseña",
    },
  },

  validation: {
    rutDigits: "El RUT debe tener entre 7 y 8 dígitos",
    rutDvExpected: (dv: string) => `El dígito verificador esperado es ${dv}`,
    passwordMismatch: "Las contraseñas no coinciden",
    rutTakenWithEmail: "El RUT y el correo electrónico ya están registrados.",
    rutTaken: "El RUT ya está registrado por otro usuario.",
    emailTaken: "El correo electrónico ya está registrado por otro usuario.",
    rutTakenShort: "RUT ya registrado",
    emailTakenShort: "Correo ya registrado",
    checking: "Verificando...",
  },

  password: {
    title: "Cambiar contraseña",
    newPassword: "Nueva contraseña",
    confirmPassword: "Confirmar contraseña",
    changeError: "No se pudo cambiar la contraseña",
    submit: "Cambiar contraseña",
    saving: "Guardando...",
    cancel: "Cancelar",
    showAriaLabel: "Mostrar contraseña",
  },

  confirmDialog: {
    deleteTitle: (nombres: string, apellidos: string) =>
      `¿Eliminar a ${nombres} ${apellidos}?`,
    deleteWarning:
      "Esta acción es irreversible. Se eliminará permanentemente toda la información asociada a este usuario y no podrá ser recuperada.",
    cancel: "Cancelar",
    confirm: "Eliminar",
  },

  accessibility: {
    showPassword: "Ver contraseña",
    hidePassword: "Ocultar contraseña",
  },
} as const;
