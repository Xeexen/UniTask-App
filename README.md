# 🗂️ Sistema de Gestión de Tareas para Equipos de TI

Aplicación web diseñada para mejorar la organización, asignación y seguimiento de tareas dentro de equipos de Tecnologías de la Información. El sistema permite gestionar usuarios, equipos, roles y tareas de manera centralizada y colaborativa.

---

## 🚀 Tecnologías Utilizadas

### Frontend
- Kotlin
- Jetpack Compose (UI declarativa)

### Backend
- Kotlin
- Spring Boot
- Arquitectura Hexagonal (Ports & Adapters)
- API REST

### Base de Datos
- PostgreSQL

### DevOps
- Docker
- Docker Compose

---

## 🧠 Arquitectura

El sistema sigue una arquitectura **cliente-servidor**:

- **Frontend:** Aplicación web desarrollada con Jetpack Compose
- **Backend:** API REST en Spring Boot con arquitectura hexagonal
- **Base de datos:** PostgreSQL en contenedor Docker

La arquitectura hexagonal permite desacoplar la lógica de negocio de la infraestructura, facilitando pruebas, mantenimiento y escalabilidad.

---

## ⚙️ Funcionalidades Principales

✔ Registro e inicio de sesión de usuarios  
✔ Creación y administración de equipos  
✔ Asignación de roles dentro de los equipos  
✔ Creación, edición y eliminación de tareas  
✔ Asignación de tareas a miembros  
✔ Estados de tarea (Pendiente, En progreso, Finalizada, Cancelada)  
✔ Notificaciones por asignación o vencimiento de tareas  

---

## 🖥️ Requisitos

- Docker y Docker Compose
- JDK 17 (opcional si se ejecuta fuera de contenedor)
- Navegador web moderno

---

## 🐳 Ejecución con Docker

### 1️⃣ Clonar el repositorio

```bash
git clone https://github.com/Xeexen/UniTask-App.git
cd UniTask-App
