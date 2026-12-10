# Changelog

Theo [Keep a Changelog](https://keepachangelog.com/vi/1.1.0/) và [SemVer](https://semver.org/lang/vi/).

## [Unreleased]

### Added
- Bộ tài liệu nền: PRD, ERD, kiến trúc, ADR-0001..0003, API, chiến lược test, coding conventions, glossary.
- Walking skeleton: monorepo, Docker Compose (PostgreSQL 18), backend Spring Boot 4 (modular monolith, hexagonal) với Flyway, health check, `GET /api/v1/categories`; frontend Next.js 16 hiển thị cây danh mục.
- Test kiến trúc (Spring Modulith, ArchUnit, eslint-plugin-boundaries), integration test với Testcontainers, CI GitHub Actions.
