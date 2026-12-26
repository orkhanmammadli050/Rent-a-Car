# 🚗 Rent-a-Car API

Avtomobil icarəsi platforması üçün REST API. Spring Boot 4 və Spring Security ilə qurulub, JWT əsaslı autentifikasiya və rol-əsaslı icazə sistemi daxildir.

## ✨ Əsas funksionallıq

- JWT ilə qeydiyyat / giriş, rol-əsaslı icazələr (USER / ADMIN)
- Avtomobillərin idarə edilməsi: axtarış, filtrləmə (marka, qiymət, status), əlçatanlıq yoxlaması
- İcarə əməliyyatları: yaratma, tamamlama, ləğv etmə — tarix overlap yoxlaması ilə
- Avtomobil şəkillərinin yüklənməsi
- Müştəri rəyləri (review) sistemi
- Admin dashboard: ümumi gəlir, ən çox icarəyə verilən avtomobil, statistika
- Swagger/OpenAPI sənədləşməsi

## 🛠️ Texnologiyalar

- **Java 17+**, **Spring Boot 4**
- Spring Security + JWT (jjwt)
- Spring Data JPA + Hibernate
- PostgreSQL
- Lombok
- JUnit 5, Mockito, AssertJ (unit testlər)
- H2 (in-memory, repository testləri üçün)
- springdoc-openapi (Swagger UI)

## 🐳 Docker ilə işə salmaq (ən asan yol)

Yalnız [Docker Desktop](https://www.docker.com/products/docker-desktop/) lazımdır. Java, Maven və PostgreSQL quraşdırmağa ehtiyac yoxdur.

1. Repo-nu klonlayın:
   ```bash
   git clone https://github.com/orkhanmammadli050/Rent-a-Car.git
   cd Rent-a-Car
   ```

2. Layihə qovluğunda `.env` faylı yaradın:
   ```
   DB_PASSWORD=sizin_sifreniz
   JWT_SECRET=en-azi-32-simvoldan-ibaret-gizli-acar-sozunuz
   ```

3. İşə salın:
   ```bash
   docker compose up --build
   ```

4. Swagger UI-ni açın: http://localhost:8080/swagger-ui.html

Dayandırmaq üçün `Ctrl+C` və ya `docker compose down`.

Docker-dəki bazada istifadəçini admin etmək üçün:
```bash
docker compose exec db psql -U postgres -d rentacar_db -c "UPDATE users SET role = 'ADMIN' WHERE username = 'istifadeci_adi';"
```

## 📋 Tələblər (Docker-siz işə salmaq üçün)

- Java 17 və ya daha yüksək
- Maven (və ya daxili `./mvnw` wrapper)
- PostgreSQL verilənlər bazası

## ⚙️ Quraşdırma

1. Repo-nu klonlayın:
   ```bash
   git clone https://github.com/orkhanmammadli050/Rent-a-Car.git
   cd Rent-a-Car
   ```

2. PostgreSQL-də verilənlər bazası yaradın:
   ```sql
   CREATE DATABASE rentacar_db;
   ```

3. Mühit dəyişənlərini təyin edin:

   | Dəyişən | Təsvir |
   |---|---|
   | `DB_PASSWORD` | PostgreSQL şifrəniz |
   | `JWT_SECRET` | JWT token imzalamaq üçün minimum 32 simvollu gizli açar |

   Nümunə (Linux/Mac):
   ```bash
   export DB_PASSWORD=sizin_sifreniz
   export JWT_SECRET=en-azi-32-simvoldan-ibaret-gizli-acar-sozunuz
   ```

   Windows (PowerShell):
   ```powershell
   $env:DB_PASSWORD="sizin_sifreniz"
   $env:JWT_SECRET="en-azi-32-simvoldan-ibaret-gizli-acar-sozunuz"
   ```

4. Layihəni işə salın (Windows-da `.\mvnw.cmd spring-boot:run`):
   ```bash
   ./mvnw spring-boot:run
   ```

   Tətbiq `http://localhost:8080` ünvanında işə düşəcək.

## 👤 Admin hesabı

Yeni istifadəçilər `USER` rolu alır. Admin etmək üçün qeydiyyatdan sonra bazada işlədin:

```sql
UPDATE users SET role = 'ADMIN' WHERE username = 'istifadeci_adi';
```

## 📖 API Sənədləşməsi

Tətbiq işə düşdükdən sonra Swagger UI buradan əlçatandır:
```
http://localhost:8080/swagger-ui.html
```

## 🧪 Testlərin işlədilməsi

```bash
./mvnw test
```

Layihə üç səviyyədə test əhatəsinə malikdir:
- **Servis səviyyəsi** (Mockito) — biznes məntiqi
- **Controller səviyyəsi** (`@WebMvcTest`) — HTTP davranışı, autentifikasiya/icazələr
- **Repository səviyyəsi** (`@DataJpaTest`, H2) — real sorğuların yoxlanması

## 📁 Layihə strukturu

```
src/main/java/com/rentacar/
├── config/          # CORS, Swagger, statik fayl konfiqurasiyası
├── controllers/      # REST endpoint-lər
├── dtos/              # Request/Response obyektləri
├── enums/             # CarStatus, RentalStatus, Role
├── exceptions/        # Mərkəzi xəta idarəetməsi
├── mappers/           # Entity ↔ DTO çevrilməsi
├── models/            # JPA entity-ləri
├── repositories/      # Spring Data JPA repository-ləri
├── security/          # JWT, Spring Security konfiqurasiyası
├── services/          # Biznes məntiqi
└── storage/           # Fayl yükləmə xidməti
```

## 🔐 Rollar və icazələr

| Endpoint | USER | ADMIN |
|---|---|---|
| Avtomobillərə baxmaq | ✅ | ✅ |
| İcarə yaratmaq | ✅ | ❌ |
| Avtomobil əlavə/silmək | ❌ | ✅ |
| Dashboard statistikası | ❌ | ✅ |
| Müştəri idarəetməsi | öz profili | hamısı |