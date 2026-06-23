# Bai 3 - Dat hang va quan ly don hang

## Chay project

```bash
mvnw.cmd spring-boot:run
```

## Tai khoan mau

Mat khau cua tat ca tai khoan mau: `123456`

- `admin@milktea.com` - `ROLE_ADMIN`
- `staff@milktea.com` - `ROLE_STAFF`
- `customer@milktea.com` - `ROLE_USER` (customer)

## API chinh

- `POST /api/auth/register`: dang ky customer moi.
- `POST /api/auth/login`: dang nhap, nhan access token va refresh token.
- `GET /api/products`: xem san pham.
- `POST /api/products`, `PUT /api/products/{id}`, `DELETE /api/products/{id}`: `ROLE_ADMIN` hoac `ROLE_STAFF`.
- `POST /api/orders`: customer dat hang, yeu cau `ROLE_USER`.
- `GET /api/orders/my`: customer xem lich su cua minh, yeu cau `ROLE_USER`.
- `GET /api/orders`: staff/admin xem tat ca don, yeu cau `ROLE_STAFF` hoac `ROLE_ADMIN`.
- `PUT /api/orders/{id}/status`: staff cap nhat trang thai, yeu cau `ROLE_STAFF`.

Trang thai hop le: `PENDING`, `PREPARING`, `COMPLETED`, `CANCELED`.

Header cho API can xac thuc:

```http
Authorization: Bearer <accessToken>
```
