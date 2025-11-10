# SynapseDB - Festival Management System

A modern, full-stack web application for managing festival data with a beautiful, responsive user interface. Built with Node.js, Express, PostgreSQL, and vanilla JavaScript.

## Features

- **Full CRUD Operations**: Create, Read, Update, and Delete festival records
- **Real-time Statistics**: Display total festivals, unique years, and latest festival
- **Search Functionality**: Quickly find festivals by ID, theme, or year
- **Responsive Design**: Works seamlessly on desktop, tablet, and mobile devices
- **Modern UI/UX**: Clean, gradient-based design with smooth animations
- **Form Validation**: Client and server-side validation for data integrity
- **RESTful API**: Well-structured API endpoints for easy integration
- **Error Handling**: Comprehensive error handling with user-friendly messages
- **Confirmation Dialogs**: Safe deletion with confirmation prompts

## Technologies Used

### Backend
- **Node.js** - JavaScript runtime
- **Express.js** - Web application framework
- **PostgreSQL** - Relational database
- **pg** - PostgreSQL client for Node.js
- **CORS** - Cross-Origin Resource Sharing middleware

### Frontend
- **HTML5** - Semantic markup
- **CSS3** - Modern styling with flexbox and grid
- **Vanilla JavaScript** - No framework dependencies
- **Fetch API** - For HTTP requests

## Prerequisites

Before you begin, ensure you have the following installed:
- [Node.js](https://nodejs.org/) (v14 or higher)
- [PostgreSQL](https://www.postgresql.org/) (v12 or higher)
- npm (comes with Node.js)

## Installation & Setup

### 1. Clone the Repository

```bash
git clone <repository-url>
cd SynapseDB
```

### 2. Install Dependencies

```bash
npm install
```

### 3. Set Up PostgreSQL Database

First, make sure PostgreSQL is running on your system.

#### Create the Database

```bash
# Connect to PostgreSQL
psql -U postgres

# Create the database
CREATE DATABASE festivaldb;

# Exit psql
\q
```

#### Run the Setup Script

```bash
# Execute the database setup script
psql -U postgres -d festivaldb -f setup_database.sql
```

This will:
- Create the `Festival` table
- Insert 16 sample festival records
- Set up proper constraints

### 4. Configure Database Connection

Edit the database configuration in `server.js` (lines 16-21):

```javascript
const pool = new Pool({
    host: process.env.DB_HOST || 'localhost',
    port: process.env.DB_PORT || 5432,
    database: process.env.DB_NAME || 'festivaldb',
    user: process.env.DB_USER || 'postgres',
    password: process.env.DB_PASSWORD || 'your_password', // CHANGE THIS!
});
```

**Option 1**: Edit directly in `server.js`
```javascript
password: 'your_actual_password'
```

**Option 2**: Use environment variables (recommended)
```bash
export DB_PASSWORD=your_actual_password
```

### 5. Start the Server

```bash
npm start
```

For development with auto-reload:
```bash
npm run dev
```

The server will start on `http://localhost:3000`

## Usage

### Access the Application

Open your web browser and navigate to:
```
http://localhost:3000
```

### API Endpoints

The application provides the following RESTful API endpoints:

#### Get All Festivals
```http
GET /api/festivals
```

#### Get Single Festival
```http
GET /api/festivals/:id
```

#### Create Festival
```http
POST /api/festivals
Content-Type: application/json

{
  "festival_id": "F2026",
  "theme": "Neon Nights",
  "festival_year": "2026",
  "start_date": "2026-08-15",
  "end_date": "2026-08-18"
}
```

#### Update Festival
```http
PUT /api/festivals/:id
Content-Type: application/json

{
  "theme": "Updated Theme",
  "festival_year": "2026",
  "start_date": "2026-08-15",
  "end_date": "2026-08-18"
}
```

#### Delete Festival
```http
DELETE /api/festivals/:id
```

#### Get Statistics
```http
GET /api/stats
```

#### Health Check
```http
GET /api/health
```

## Project Structure

```
SynapseDB/
├── server.js                 # Backend API server
├── setup_database.sql        # Database schema and seed data
├── package.json             # Node.js dependencies
├── FestivalManager.java     # Java Swing version (legacy)
├── public/                  # Frontend files
│   ├── index.html          # Main HTML page
│   ├── styles.css          # CSS styling
│   └── app.js              # Frontend JavaScript
└── README.md               # This file
```

## Database Schema

### Festival Table

| Column         | Type         | Description                    |
|----------------|--------------|--------------------------------|
| festival_id    | VARCHAR(10)  | Primary key, unique identifier |
| theme          | VARCHAR(100) | Festival theme/name            |
| festival_year  | VARCHAR(4)   | Year of the festival           |
| start_date     | DATE         | Festival start date            |
| end_date       | DATE         | Festival end date              |

**Constraints**:
- `festival_id` is the primary key
- `end_date` must be >= `start_date`
- All fields are required (NOT NULL)

## Features in Detail

### Add Festival
1. Fill in all required fields in the form
2. Click "Add Festival"
3. The festival will be added to the database and displayed in the table

### Edit Festival
1. Click the "Edit" button on any festival row
2. The form will be populated with the festival data
3. Modify the fields (except Festival ID)
4. Click "Update Festival"

### Delete Festival
1. Click the "Delete" button on any festival row
2. Confirm the deletion in the modal dialog
3. The festival will be permanently removed

### Search
- Type in the search box to filter festivals by ID, theme, or year
- Results update in real-time as you type

## Environment Variables

You can use environment variables to configure the application:

```bash
DB_HOST=localhost          # Database host
DB_PORT=5432              # Database port
DB_NAME=festivaldb        # Database name
DB_USER=postgres          # Database user
DB_PASSWORD=your_password # Database password
PORT=3000                 # Server port
```

## Troubleshooting

### Database Connection Failed

**Error**: `Database connection failed!`

**Solutions**:
- Verify PostgreSQL is running: `sudo systemctl status postgresql`
- Check database credentials in `server.js`
- Ensure the database exists: `psql -U postgres -l`

### Port Already in Use

**Error**: `Error: listen EADDRINUSE: address already in use :::3000`

**Solutions**:
- Change the port in `server.js` or use environment variable: `PORT=3001 npm start`
- Kill the process using the port: `lsof -ti:3000 | xargs kill`

### Cannot Find Module

**Error**: `Error: Cannot find module 'express'`

**Solution**:
```bash
rm -rf node_modules package-lock.json
npm install
```

## Development

### Running in Development Mode

```bash
npm run dev
```

This uses `nodemon` to automatically restart the server when files change.

### Testing the API

You can test the API using curl:

```bash
# Get all festivals
curl http://localhost:3000/api/festivals

# Create a festival
curl -X POST http://localhost:3000/api/festivals \
  -H "Content-Type: application/json" \
  -d '{
    "festival_id": "F2027",
    "theme": "Test Festival",
    "festival_year": "2027",
    "start_date": "2027-07-01",
    "end_date": "2027-07-05"
  }'

# Update a festival
curl -X PUT http://localhost:3000/api/festivals/F2027 \
  -H "Content-Type: application/json" \
  -d '{
    "theme": "Updated Festival",
    "festival_year": "2027",
    "start_date": "2027-07-01",
    "end_date": "2027-07-05"
  }'

# Delete a festival
curl -X DELETE http://localhost:3000/api/festivals/F2027
```

## Security Considerations

- **SQL Injection**: Protected using parameterized queries
- **XSS Protection**: HTML escaping in the frontend
- **CORS**: Enabled for cross-origin requests
- **Input Validation**: Both client-side and server-side validation

## Future Enhancements

- [ ] User authentication and authorization
- [ ] Data export (CSV, JSON, PDF)
- [ ] Advanced filtering and sorting
- [ ] Image upload for festivals
- [ ] Calendar view
- [ ] Multi-user support with roles
- [ ] Real-time updates with WebSockets
- [ ] Data analytics and visualization

## License

This project is licensed under the MIT License.

## Credits

Created as part of the SynapseDB Database Management System project.

## Support

For issues, questions, or contributions, please open an issue in the repository.

---

**Happy Festival Managing!** 🎭🎉
