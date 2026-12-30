<p align="center" ><img width ='150' height ='150' src='https://oss.byfly.top/blog/44c556a1d0af4fb3b9dc587e8611f940.png'></p>

<h1 align="center">Terminal</h1>
<p align="center">
    <a href="https://gitee.com/achen-gg/terminal/stargazers"><img src="https://gitee.com/achen-gg/terminal/badge/star.svg?theme=white" alt="Gitee stars"></a>
</p>

[简体中文](./README.md)

![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.11-brightgreen)
![Vue](https://img.shields.io/badge/Vue-3.5.42-brightgreen)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue)
![License](https://img.shields.io/badge/License-MIT-yellow)

A modern blogging system with a Spring Boot 4 backend and a Vue 3 frontend. It provides a full suite of blog management tools and a polished reader experience.

> Visit the site at https://byfly.top
>
> Version 3.0 is currently deployed. Versions 1.0 and 2.0 are no longer maintained.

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

- **Separate frontend and backend** for efficient development and easier maintenance with Spring Boot 4 and Vue 3.
- **Full admin console** for managing articles, categories, tags, knowledge bases, blogroll links, and more.
- **Markdown support** with a built-in editor and rich formatting options.
- **Full-text search** powered by Lucene for fast article searches.
- **File management** with MinIO and Qiniu Cloud object storage for uploading and managing files.
- **AI-generated summaries** via the DeepSeek API.
- **Responsive design** for mobile devices and a range of screen sizes.
- **Sa-Token authentication** with a lightweight, high-performance authentication and authorization framework.
- **Analytics** with article page-view statistics and a visual dashboard.
- **WeChat mini program** built with uni-app.

## 🛠 Technology Stack

### Backend

| Technology | Version | Purpose |
|------------|---------|---------|
| Spring Boot | 4.0.11 | Backend framework |
| MyBatis-Plus | 3.5.19 | ORM and persistence framework |
| MySQL | 8.0 | Database with MySQL Connector/J 8.0.33 as the JDBC driver |
| Sa-Token | 1.46.0 | Authentication and authorization framework |
| Lucene | 8.11.1 | Full-text search engine |
| MinIO Java SDK | 8.2.1 | MinIO object storage client |
| Qiniu Cloud Java SDK | 7.19.0 | Qiniu Cloud object storage client |
| DeepSeek API | `deepseek-chat` | Model used to generate summaries |
| Redis | Depends on the deployment | Cache and session storage using Spring Data Redis 4.0.10 |

### Web Frontend

| Technology | Version | Purpose |
|------------|---------|---------|
| Vue | 3.5.42 | Web frontend framework |
| Vite | 8.2.2 | Web build tool |
| BeUI (`beui-vue`) | 0.3.1 | UI component library |
| Element Plus | 2.14.5 | UI component library |
| Tailwind CSS | 3.4.19 | CSS framework |
| Pinia | 2.3.1 | State management |
| Vue Router | 4.6.4 | Routing |
| Axios | 1.20.0 | HTTP client |
| Nuxt | 3.21.2 | Server-side rendering framework for `terminal-nuxt3-web` |

### Mini Program

| Technology | Version | Purpose |
|------------|---------|---------|
| uni-app | `3.0.0-alpha-5010320260611001` | Mini program development framework |
| Vue | 3.5.38 | Frontend framework |
| Pinia | 2.3.1 | State management |
| Vite | 5.2.8 | Build tool |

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

## ✨页面预览

### 前端

<table class="terminal-image-gallery terminal-image-gallery--3" data-columns="3" role="presentation">
<tbody>
<tr>
<td><img src="https://minio.byfly.top/blog/f78471a1d7e74037bd680f429a385e6b.png" alt="图片" loading="lazy" /></td>
<td><img src="https://minio.byfly.top/blog/83d1419ccf314cc4a4766e3816f2234f.png" alt="图片" loading="lazy" /></td>
<td><img src="https://minio.byfly.top/blog/eb97171a0af34bfc84ea2265913c4216.png" alt="图片" loading="lazy" /></td>
</tr>
</tbody>
</table>

### 后台管理

<table class="terminal-image-gallery terminal-image-gallery--4" data-columns="4" role="presentation">
<tbody>
<tr>
<td><img src="https://oss.byfly.top/2026/12/30/e947ba0905374579a3a1effb11af6678.png" alt="8c97cb3af1ea0cf19973480e8cff55ca.png" loading="lazy" /></td>
<td><img src="https://oss.byfly.top/2026/12/30/e8d35d8d4fba4cbb8fdcde9413e65024.png" alt="d67b051b3096d42540ddc6434a4a8ae0.png" loading="lazy" /></td>
<td><img src="https://oss.byfly.top/2026/12/30/a0e832812e6340bfa5871f1e7dabfbb8.png" alt="88b8305ee6ff4d45c44473b4fa98a5d6.png" loading="lazy" /></td>
<td><img src="https://oss.byfly.top/2026/12/30/1f76fab9f1e94386906058a46843a1b7.png" alt="5bf1d62f33c229b691cafb2fe401765c.png" loading="lazy" /></td>
</tr>
</tbody>
</table>

### 小程序端

<table class="terminal-image-gallery terminal-image-gallery--4" data-columns="4" role="presentation">
<tbody>
<tr>
<td><img src="https://minio.byfly.top/blog/45a1bf96691d4963b6615129364da4be.jpg" alt="微信图片_20261218092905_81_2.jpg" loading="lazy" /></td>
<td><img src="https://minio.byfly.top/blog/55ba76f5ddf44fa98d476ac0bf2ae79d.jpg" alt="微信图片_20261218092905_82_2.jpg" loading="lazy" /></td>
<td><img src="https://minio.byfly.top/blog/8a0a9b76c8c34576992ece73ce40ac3e.jpg" alt="微信图片_20261218092905_83_2.jpg" loading="lazy" /></td>
<td><img src="https://minio.byfly.top/blog/4a86033a50234cd7a8aa53475411d7a1.jpg" alt="微信图片_20261218092905_84_2.jpg" loading="lazy" /></td>
</tr>
</tbody>
</table>


## 📦 Quick Start

### Prerequisites

- **Backend** requires JDK 17+, Maven 3.6+, and MySQL 8.0+.
- **Web frontend** requires Node.js 20.19+ (within 20.x) or 22.12+, plus npm 8+.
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
2. Configure the MinIO and Qiniu Cloud object storage endpoints.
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
7. **IP blocklist** lets administrators block IP addresses associated with suspicious traffic in one click.
8. **System monitoring** automatically analyzes traffic, certificate information, and visitor IP logs.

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
