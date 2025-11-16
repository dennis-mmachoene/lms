# LMS Platform - Production-Ready Learning Management System

A comprehensive, enterprise-grade Learning Management System built with Spring Boot, PostgreSQL (Supabase), and Thymeleaf.

## 🚀 Features

### For Students
- Browse and search courses by category
- Enroll in courses
- Track learning progress
- View course materials (videos, documents, text)
- Dashboard with enrollment statistics
- Certificate upon completion

### For Instructors
- Create and manage courses
- Upload course materials (videos, PDFs, images)
- Organize lessons with drag-and-drop ordering
- Publish/unpublish courses
- Track student enrollments and progress
- Analytics dashboard

### For Admins
- Manage all users (students, instructors)
- Oversee all courses
- Platform statistics and analytics
- User role management
- Enable/disable accounts

## 🛠️ Technology Stack

- **Backend:** Spring Boot 3.2.0, Java 17
- **Database:** PostgreSQL (via Supabase)
- **Storage:** Supabase Storage
- **Security:** Spring Security with BCrypt
- **Template Engine:** Thymeleaf
- **Frontend:** Tailwind CSS, Font Awesome
- **Build Tool:** Maven

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6+
- Supabase account
- IDE (IntelliJ IDEA, Eclipse, or VS Code)

## 🔧 Setup Instructions

### 1. Clone the Repository

```bash
git clone <your-repo-url>
cd lms-platform
```

### 2. Configure Supabase

1. Create a new project at [supabase.com](https://supabase.com)
2. Go to **Project Settings → Database** and note:
   - Database URL
   - Database password
3. Go to **Project Settings → API** and note:
   - Project URL
   - anon/public key
   - service_role key
4. Create a storage bucket named `course-materials` in **Storage**

### 3. Update application.properties

Edit `src/main/resources/application.properties`:

```properties
# Database Configuration
spring.datasource.url=jdbc:postgresql://db.YOUR-PROJECT-REF.supabase.co:5432/postgres
spring.datasource.username=postgres
spring.datasource.password=YOUR-DB-PASSWORD

# Supabase Configuration
supabase.url=https://YOUR-PROJECT-REF.supabase.co
supabase.anon-key=YOUR-ANON-KEY
supabase.service-key=YOUR-SERVICE-ROLE-KEY
supabase.storage.bucket=course-materials
```

### 4. Build and Run

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The application will start at `http://localhost:8080`

## 👥 Default User Roles

After first run, you'll need to manually create an admin user in the database or register as a student/instructor.

### Create Admin User (SQL)

```sql
INSERT INTO users (first_name, last_name, email, password, role, enabled, account_non_locked, created_at, updated_at)
VALUES ('Admin', 'User', 'admin@lms.com', '$2a$10$encrypted-password-here', 'ADMIN', true, true, NOW(), NOW());
```

For password encryption, use any online BCrypt generator or create via the registration page and update the role.

## 📁 Project Structure

```
src/main/java/com/lms/
├── config/              # Security, Supabase, and Web configuration
├── controller/          # MVC Controllers
├── dto/                 # Data Transfer Objects
├── model/              # JPA Entities
├── repository/         # Spring Data JPA Repositories
├── security/           # Custom security implementations
└── service/            # Business logic layer

src/main/resources/
├── templates/          # Thymeleaf templates
│   ├── auth/          # Login, Registration
│   ├── courses/       # Course browsing and viewing
│   ├── student/       # Student dashboard and learning
│   ├── instructor/    # Instructor course management
│   └── admin/         # Admin panel
└── application.properties
```

## 🔒 Security Features

- BCrypt password encryption
- Role-based access control (RBAC)
- CSRF protection
- Session management
- Method-level security
- Secure file uploads

## 🎨 UI Features

- Modern, responsive design with Tailwind CSS
- Mobile-friendly interface
- Intuitive navigation
- Real-time progress tracking
- Flash messages for user feedback
- Card-based layouts

## 📦 File Upload

Supported file types:
- **Thumbnails:** JPG, PNG (recommended: 800x450px)
- **Videos:** MP4, MOV, AVI
- **Documents:** PDF, DOCX, PPTX
- **Max file size:** 50MB

## 🚀 Deployment

### Heroku Deployment

1. Create a Heroku app
2. Add PostgreSQL addon or use Supabase connection
3. Set environment variables
4. Deploy:

```bash
heroku create your-app-name
git push heroku main
```

### Docker Deployment

Create `Dockerfile`:

```dockerfile
FROM openjdk:17-slim
COPY target/lms-platform-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

Build and run:

```bash
docker build -t lms-platform .
docker run -p 8080:8080 lms-platform
```

## 📊 Database Schema

The application uses JPA to auto-generate tables:
- `users` - User accounts
- `courses` - Course information
- `lessons` - Course content
- `enrollments` - Student-course relationships

## 🧪 Testing

Run tests:

```bash
mvn test
```

## 📝 API Endpoints

### Public
- `GET /` - Homepage
- `GET /courses/browse` - Browse courses
- `GET /courses/{id}` - View course details
- `GET /login` - Login page
- `GET /register` - Registration page

### Student (Authenticated)
- `GET /student/dashboard` - Student dashboard
- `POST /student/enroll/{courseId}` - Enroll in course
- `GET /student/course/{courseId}` - View enrolled course
- `GET /student/lesson/{lessonId}` - View lesson

### Instructor (Authenticated)
- `GET /instructor/dashboard` - Instructor dashboard
- `GET /instructor/courses/new` - Create course form
- `POST /instructor/courses/new` - Create course
- `GET /instructor/courses/{id}` - View course
- `POST /instructor/courses/{id}/publish` - Publish course

### Admin (Authenticated)
- `GET /admin/dashboard` - Admin dashboard
- `GET /admin/users` - Manage users
- `GET /admin/courses` - Manage courses

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License.

## 👨‍💻 Author

Built with ❤️ using Spring Boot and modern web technologies.

## 🆘 Troubleshooting

### Database Connection Issues
- Verify Supabase credentials
- Check firewall settings
- Ensure database is accessible

### File Upload Issues
- Check Supabase storage bucket permissions
- Verify file size limits
- Confirm storage bucket name matches configuration

### Authentication Issues
- Clear browser cookies
- Check password encryption
- Verify user roles in database

## 📚 Additional Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Supabase Documentation](https://supabase.com/docs)
- [Thymeleaf Documentation](https://www.thymeleaf.org/documentation.html)
- [Tailwind CSS Documentation](https://tailwindcss.com/docs)

---

**Note:** This is a production-ready application suitable for portfolio demonstration and real-world deployment.