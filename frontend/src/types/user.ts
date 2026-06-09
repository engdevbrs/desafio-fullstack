export interface User {
  id: number;
  nombres: string;
  apellidos: string;
  rut: number;
  dv: string;
  fechaNacimiento: string;
  correoElectronico: string;
}

export interface UserRequest {
  nombres: string;
  apellidos: string;
  rut: number;
  dv: string;
  fechaNacimiento: string;
  correoElectronico: string;
  contrasena: string;
}

export interface UserUpdateRequest {
  nombres: string;
  apellidos: string;
  rut: number;
  dv: string;
  fechaNacimiento: string;
  correoElectronico: string;
}

export interface ChangePasswordRequest {
  contrasena: string;
}

export type UserFormData = UserRequest;
export type UserUpdateFormData = UserUpdateRequest;
