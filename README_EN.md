# Terminal Blog System

[简体中文](./README.md)

A modern blogging system built with Spring Boot and Vue 3. It uses a separate frontend and backend and provides a full suite of blog management tools and a polished reader experience.

>Visit the site at https://byfly.top
>
>Version 3.0 is currently deployed. Versions 1.0 and 2.0 are no longer maintained.

![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0-brightgreen)
![Vue](https://img.shields.io/badge/Vue-3.2-brightgreen)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue)
![License](https://img.shields.io/badge/License-MIT-yellow)

### Terminal 3.0 Release

- Terminal 3.0 introduces a new visual design and interactions across the desktop site and mini program.
- The mini program now matches the desktop site's design, follows the system light or dark theme, and features a custom floating pill-shaped navigation bar.

### Architecture and Design Overhaul

- Redesigned the public-facing pages and all four types of homepage sidebar cards with a minimal, neutral palette and updated interactions.
- Unified the design of the Creator Center and admin console, removed ECharts, and standardized the colors used in the action columns of admin tables.

### New Features

- Added a forgotten-password reset flow to the public site and a one-click password reset action to user management in the admin console.
- Moved Sa-Token session storage to Redis so user sessions and tokens remain valid when the backend restarts.
- Added a Random Walk entry point to the desktop site that lets readers discover published articles at random without repeats.
- Added Redis-backed session and device management to the admin console and Creator Center, with options to view device details and safely sign devices out.
- Added a site changelog to the public site and admin console to track changes in each release.
- Added drag-and-drop uploads for multi-image layouts in Markdown.

### User Experience Improvements

- Refined the quick-edit shortcut, interaction toolbar, original and republished content attribution, and title entrance animation on article pages.
- Updated routing so users return to the public homepage when their session expires or they sign out, reducing disruptive redirects.
- Improved the layout of the interactions page in the Creator Center and the reporting pipeline for system monitoring data.
- Standardized notifications across the site and streamlined sign-in.
- Redesigned the mini program's bottom navigation using Apple's Liquid Glass as a reference, fixed the highlight jumping when users tap a different tab, and smoothed page transitions.
- Refined the admin dashboard colors and layout, fixed flicker when expanding the sidebar, and resolved dropdown clipping.
- Added row numbers to category and tag lists, marked pinned homepage articles with a small red dot in the upper-right corner, and added a confetti animation for successful sign-ups.

## 🚀 Key Features

- **Separate frontend and backend** for efficient development and easier maintenance with Spring Boot and Vue 3.
- **Full admin console** for managing articles, categories, tags, knowledge bases, blogroll links, and more.
- **Markdown support** with a built-in editor and rich formatting options.
- **Full-text search** powered by Lucene for fast article searches.
- **File management** with MinIO object storage for uploading and managing files.
- **AI-generated summaries** via the DeepSeek API.
- **Responsive design** for mobile devices and a range of screen sizes.
- **Sa-Token authentication** with a lightweight, high-performance authentication and authorization framework.
- **Analytics** with article page-view statistics and a visual dashboard.
- **WeChat mini program** built with uni-app.

## 🛠 Technology Stack

### Backend

| Technology | Purpose |
|------------|---------|
| Spring Boot 4.0 | Backend framework |
| MyBatis-Plus | ORM and persistence framework |
| MySQL 8.0 | Database |
| Sa-Token | Authentication and authorization framework |
| Lucene | Full-text search engine |
| MinIO | Object storage |
| DeepSeek API | AI services |

### Web Frontend

| Technology | Purpose |
|------------|---------|
| Vue 3.2 | Frontend framework |
| Vite 4.3 | Build tool |
| Element Plus | UI component library |
| Tailwind CSS | CSS framework |
| Pinia | State management |
| Vue Router | Routing |
| Axios | HTTP client |

### Mini Program

| Technology | Purpose |
|------------|---------|
| uni-app | Mini program development framework |
| Vue 3 | Frontend framework |
| Pinia | State management |
| Vite | Build tool |

## 📁 Project Structure

```text
terminal/
├── terminal-service/               # Backend root directory
│   ├── pom.xml                     # Backend parent POM
│   ├── terminal-module-common/      # Shared module
│   ├── terminal-module-auth/        # Authentication and authorization (Sa-Token)
│   ├── terminal-module-search/      # Search module
│   ├── terminal-module-admin/       # Admin module
│   └── terminal-web/                # Backend startup module
├── terminal-web/                   # Web frontend
│   └── src/
│       ├── api/                    # API calls
│       ├── components/             # Shared components
│       ├── composables/            # Composables
│       ├── layouts/                # Layout components
│       ├── pages/                  # Page views
│       ├── router/                 # Routing configuration
│       └── stores/                 # State management
├── terminal-mp/                    # Mini program
│   └── src/
│       ├── api/                    # API calls
│       ├── components/             # Shared components
│       ├── composables/            # Composables
│       ├── pages/                  # Pages
│       ├── stores/                 # State management
│       └── utils/                  # Utility functions
└── terminal-nuxt3-web/             # Nuxt 3 frontend with SSR
```

## 📦 Quick Start

### Prerequisites

- **Backend** requires JDK 17+, Maven 3.6+, and MySQL 8.0+.
- **Web frontend** requires Node.js 16+ and npm 8+.
- **Mini program** requires WeChat Developer Tools.

### Start the Backend

```bash
# Go to the backend directory
cd terminal-service

# Build the project
mvn clean install

# Start the application
cd terminal-web
mvn spring-boot:run
```

The backend runs on port `8881` by default.

### Start the Web Frontend

```bash
# Go to the web frontend directory
cd terminal-web

# Install dependencies
npm install

# Start the development server
npm run dev
```

The web frontend runs on port `5173` by default.

### Run the Mini Program

```bash
# Go to the mini program directory
cd terminal-mp

# Install dependencies
npm install

# Start WeChat mini program development mode
npm run dev:mp-weixin

# Build the WeChat mini program
npm run build:mp-weixin
```

### Access the Applications

| Service | Address or instructions |
|---------|-------------------------|
| Blog homepage | http://localhost:5173 |
| Admin console | http://localhost:5173/admin |
| API documentation (development) | http://localhost:8881/blog/doc.html |
| Mini program | Import `terminal-mp/dist/build/mp-weixin` into WeChat Developer Tools. |

## 🔧 Core Functionality

### Public Site

- **Articles** include list and detail views and filters by category or tag.
- **Knowledge bases** support browsing, table-of-contents navigation, and links to the previous and next entries.
- **Search** uses Lucene for full-text search.
- **Archives** group articles by month.
- **Blogroll** displays links and accepts submissions.
- **Statistics** cover articles, categories, tags, and page views.

### Administration

- **Dashboard** shows statistics and charts.
- **Article management** supports publishing, editing, deleting, and pinning articles.
- **Knowledge base management** supports maintaining knowledge bases, editing their tables of contents, and managing publication.
- **Category management** supports creating, viewing, updating, and deleting categories.
- **Tag management** supports creating, viewing, updating, and deleting tags.
- **Blogroll management** supports reviewing and editing links.
- **File management** supports file uploads to MinIO.
- **Blog settings** let you configure basic site information.
- **User management** supports password changes.

### Mini Program

- **Home** shows blog information, statistics, and the latest articles.
- **Article list** supports paginated loading and pull-to-refresh.
- **Article detail** renders Markdown and links to the previous and next articles.
- **Category browsing** lets readers view the category list and articles in each category.
- **Tag browsing** lets readers explore a tag cloud and the articles associated with each tag.
- **Article archives** are grouped by year and month on a timeline.
- **Knowledge base browsing** includes a list of knowledge bases, tables of contents, and articles.
- **Short posts** shows a feed of updates.
- **Blogroll** displays links to other sites.
- **Search** supports article search and search history.
- **About** shows author information, statistics, and a menu.

## ⚙️ Configuration

### Backend Configuration

The backend configuration file is located at `terminal-service/terminal-web/src/main/resources/application.yml`.

The following example shows the main settings.

```yaml
# Database configuration
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/terminal
    username: root
    password: your_password

# MinIO configuration
minio:
  endpoint: http://localhost:9000
  accessKey: minioadmin
  secretKey: minioadmin
  bucketName: terminal

# Sa-Token configuration
sa-token:
  token-name: Authorization
  timeout: 86400
  active-timeout: -1
  is-concurrent: true
  token-style: uuid

# Lucene configuration
lucene:
  indexDir: /data/lucene/index

# DeepSeek AI configuration
ai:
  url: https://api.deepseek.com/v1/chat/completions
  apiKey: your_api_key
```

### Mini Program Configuration

The mini program configuration file is located at `terminal-mp/src/manifest.json`.

Configure the following settings.

- WeChat mini program AppID
- Backend API URL

## 🐳 Deployment

### Docker Deployment (Recommended)

```bash
# 1. Build the web frontend
cd terminal-web
npm run build

# 2. Package the backend
cd ../terminal-service
mvn clean package -DskipTests

# 3. Start the services with Docker Compose
docker-compose up -d
```

### Publish the Mini Program

```bash
# 1. Build the mini program
cd terminal-mp
npm run build:mp-weixin

# 2. Import dist/build/mp-weixin into WeChat Developer Tools
# 3. Upload the code and submit it for review
```

### Production Configuration

1. Update the database connection settings in `application-prod.yml`.
2. Configure the MinIO object storage endpoint.
3. Set a secure Sa-Token secret key.
4. Configure Nginx as a reverse proxy to serve static assets.
5. Enable HTTPS.
6. Configure the allowed domains for the mini program.

## 📈 Technical Highlights

1. **Event-driven processing** handles operations such as publishing and deleting articles asynchronously with Spring events.
2. **Scheduled tasks** record daily page-view statistics automatically.
3. **Search indexing** initializes the Lucene index automatically at startup.
4. **Markdown rendering** supports custom link attributes and image handling.
5. **Email notifications** automatically communicate the results of blogroll link reviews.
6. **Shared backend API** serves both the web frontend and the mini program.

## 🤝 Contributing

Issues and pull requests are welcome.

1. Fork the repository.
2. Create a feature branch (`git checkout -b feature/xxx`).
3. Commit your changes (`git commit -m 'Add xxx'`).
4. Push the branch (`git push origin feature/xxx`).
5. Open a pull request.

## 📄 License

This project is open source under the [MIT License](./LICENSE).

## 📧 Contact

- Project website https://byfly.top
- Issue tracker https://gitee.com/achen-gg/terminal/issues

---

If you like the project, give it a star 🌟
