# Secure File Vault Service (Spring Boot)

A production-style Spring Boot REST API for uploading, storing, downloading, and deleting files with metadata persistence and integrity hashing.

## Features
- Upload files via multipart/form-data
- Stores files on disk using randomized filenames (prevents collisions, hides originals)
- Persists metadata in DB (H2 in-memory)
- SHA-256 hash for integrity verification
- Download endpoint returns original filename
- Delete removes both DB record + stored file

## Tech Stack
- Java 17
- Spring Boot
- Spring Web
- Spring Data JPA
- H2 Database
- Lombok

## Run Locally
```bash
./mvnw clean spring-boot:run
