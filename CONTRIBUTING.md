# Quy trình làm việc

Project một người làm, nhưng vẫn làm theo quy trình của một đội: mọi thay đổi đi qua nhánh, PR, CI và tự review. Lý do: đó là thói quen cần có khi đi làm, và lịch sử repo là bằng chứng cho nhà tuyển dụng. Kiến thức nền: G1.01–G1.03, G1.10, G2.02, G5.06.

## 1. Luồng một story

```
Issue (story) ─► Nhánh từ main ─► Commit nhỏ ─► Rebase lên main ─► Push + mở PR
      ▲                                                                   │
      │                                                                   ▼
 Đóng issue ◄── Squash merge ◄── Tự review theo checklist ◄── CI xanh
```

1. **Chọn việc:** một issue trên GitHub Project, ở cột **Ready** (đạt Definition of Ready, mục 6). Chuyển sang **In Progress**.
2. **Tạo nhánh** từ `main` mới nhất:
   ```bash
   git switch main && git pull
   git switch -c feat/US-05-place-order
   ```
3. **Commit nhỏ**, mỗi commit một ý, theo Conventional Commits (mục 3).
4. **Cập nhật nhánh** trước khi mở PR: `git fetch && git rebase origin/main`, chạy lại test.
5. **Push và mở PR**, điền đủ template.
6. **CI xanh** (bắt buộc).
7. **Tự review** PR trên GitHub theo checklist (mục 5), đọc diff như đọc code của người khác.
8. **Squash merge**. Nhánh tự xóa. Issue tự đóng nhờ `Closes #12` trong PR.

## 2. Nhánh

Chiến lược: **GitHub Flow** (trunk-based với nhánh ngắn + PR + squash merge).

- `main` luôn chạy được; được bảo vệ, không push thẳng.
- Mỗi nhánh một story, sống tối đa **3 ngày**. Story lớn hơn thì chia nhỏ.
- Cập nhật nhánh bằng `rebase`, không merge `main` vào nhánh.
- Tên nhánh: `<type>/<ID>-<mô-tả-ngắn>`

| Ví dụ | Khi nào |
|---|---|
| `feat/US-05-place-order` | Tính năng theo story |
| `fix/BUG-03-cart-total-rounding` | Sửa lỗi |
| `docs/DOC-01-readme` | Tài liệu |
| `chore/INF-02-ci-pipeline` | Hạ tầng, công cụ |

Đã cân nhắc GitFlow: loại, vì quá nặng cho một người và không có nhiều bản phát hành song song (G1.03 mục 2.5).

## 3. Commit: Conventional Commits

```
<type>(<scope>): <mô tả ở thể mệnh lệnh, chữ thường, không dấu chấm cuối>

[thân: vì sao thay đổi, nếu không hiển nhiên]

[footer: Closes #12, BREAKING CHANGE: ...]
```

| type | Dùng khi | Ảnh hưởng phiên bản |
|---|---|---|
| `feat` | Thêm tính năng | MINOR |
| `fix` | Sửa lỗi | PATCH |
| `docs` | Chỉ tài liệu | — |
| `test` | Chỉ test | — |
| `refactor` | Đổi cấu trúc, không đổi hành vi | — |
| `perf` | Cải thiện hiệu năng | PATCH |
| `build`, `ci`, `chore` | Build, CI, việc vặt | — |

`scope` là tên module: `users`, `catalog`, `cart`, `orders`, `shared` (backend); `web` (frontend); `docs`, `infra`.

Ví dụ tốt:
```
feat(orders): reject order when any variant is out of stock
fix(cart): keep previous quantity when update exceeds stock
test(catalog): cover concurrent stock reservation of last item
```

Ví dụ kém: `update code`, `fix bug`, `WIP`, `Added order` (thì quá khứ, không có type).

Hook `.githooks/commit-msg` kiểm định dạng; bật một lần sau khi clone:
```bash
git config core.hooksPath .githooks
```

## 4. Phiên bản và phát hành

- **Semantic Versioning**: `MAJOR.MINOR.PATCH`. Trước bản 1 dùng `0.x.y`.
- Mốc: `v0.1.0` = bản 0 (walking skeleton), `v1.0.0` = bản 1 hoàn chỉnh.
- Mỗi lần phát hành: cập nhật `CHANGELOG.md` (định dạng Keep a Changelog), tạo tag có chú thích `git tag -a v0.1.0 -m "..."`.

## 5. Pull request

Tiêu đề PR theo Conventional Commits (vì squash merge dùng tiêu đề PR làm commit trên `main`).

Template (`.github/PULL_REQUEST_TEMPLATE.md`):

```markdown
## Story
Closes #<số issue> · <ID>: <tên story>

## Thay đổi gì và vì sao
-

## Đã cân nhắc
- <phương án khác> (loại vì ...)

## Cách kiểm tra
| Nhóm | Test |
|---|---|
| Đường chính | |
| Biên | |
| Lỗi | |
| Bất biến | |

## Checklist tự review
- [ ] Luật nghiệp vụ nằm trong aggregate, value object hoặc domain service, không nằm trong application service hay controller
- [ ] `domain` không import Spring, Jakarta, Jackson, Lombok; module khác chỉ được dùng qua `*Api` công khai và adapter ACL
- [ ] Lỗi nghiệp vụ thêm vào cây `sealed` của module và được ánh xạ trong `*ExceptionHandler`; không `catch (Exception e)` nuốt lỗi
- [ ] Service là package-private, gắn `@UseCase`/`@ReadOnlyUseCase`, theo khuôn tải → gọi domain → lưu; không gọi dịch vụ ngoài trong transaction
- [ ] Aggregate mới/đổi field → mapper persistence cập nhật và test round-trip xanh
- [ ] Thuật ngữ mới đã có trong docs/glossary.md
- [ ] Không có secret, mật khẩu, token trong code hoặc log
- [ ] Không `Instant.now()`, `Thread.sleep` trong code hoặc test
- [ ] Tên test là một câu mô tả hành vi; test lỗi kiểm cả trạng thái không đổi
- [ ] Đã thử làm hỏng code và thấy test mới chuyển đỏ
- [ ] Đổi API → cập nhật docs/api.md; quyết định lớn → có ADR
- [ ] Có migration → đạt checklist migration (mục 7)
```

## 6. Definition of Ready (trước khi bắt đầu một story)

- [ ] Có ID và mô tả dạng "Là ..., tôi muốn ..., để ..."
- [ ] Có acceptance criteria dạng Given/When/Then
- [ ] Đủ nhỏ để xong trong ≤ 3 ngày
- [ ] Biết API và bảng nào bị ảnh hưởng

## 7. Definition of Done

Mỗi mục ghi rõ **cái gì kiểm** (G5.06 mục 11.3): mục nào máy kiểm được thì giao cho máy.

| Mục | Kiểm bằng | Tự động? |
|---|---|---|
| Merge qua PR, không push thẳng `main` | Branch protection trên GitHub | ✅ |
| Commit và tiêu đề PR theo Conventional Commits | Hook `commit-msg` + kiểm tiêu đề PR trên CI | ✅ |
| Build và toàn bộ test (unit + IT) xanh | `backend-ci.yml`: `./mvnw verify`; `frontend-ci.yml`: lint, typecheck, test, build | ✅ |
| Ranh giới module và luật kiến trúc giữ nguyên | `ModularityTests` (Spring Modulith) + `HexagonalArchitectureTests` (ArchUnit) | ✅ |
| Format và lint sạch | Spotless (Java), ESLint + Prettier (TS) | ✅ |
| Có test cho hành vi mới, đủ 4 nhóm | Tự review theo checklist PR | ❌ kỷ luật |
| Chạm database → có IT với Testcontainers | Tự review | ❌ kỷ luật |
| Tài liệu cập nhật (api.md, README, ADR nếu cần) | Checklist PR | ❌ kỷ luật |
| Acceptance criteria của story đều đạt | Tự kiểm trên app chạy thật | ❌ kỷ luật |

DoD lớn dần theo bản: bản 2 thêm "không tụt coverage" (`jacoco:check`) và "có load test cho tính năng drop"; bản 3 thêm "luồng mới có log và metric".

### Checklist migration (G4.08 mục 12.6)

- [ ] Tên file `V<số>__<mo_ta>.sql`, số kế tiếp, không trùng
- [ ] Không sửa file migration đã có trên `main`
- [ ] Ràng buộc đầy đủ: `NOT NULL`, `CHECK`, `UNIQUE`, khóa ngoại
- [ ] Có index cho cột dùng để lọc hoặc nối
- [ ] IT khởi động app với `ddl-auto=validate` trên database rỗng vẫn xanh

## 8. Cài đặt môi trường

Xem [README.md](README.md#chạy-trên-máy). Sau khi clone, bật hook một lần: `git config core.hooksPath .githooks`.
