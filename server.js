/**
 * SynapseDB Festival Management System - Backend API Server
 * Node.js + Express + PostgreSQL
 * @author SynapseDB Team
 * @date November 2025
 */

const express = require('express');
const { Pool } = require('pg');
const cors = require('cors');
const path = require('path');

const app = express();
const PORT = process.env.PORT || 3000;

// ============= MIDDLEWARE =============
app.use(cors());
app.use(express.json());
app.use(express.static('public'));

// ============= DATABASE CONNECTION =============
const pool = new Pool({
    host: process.env.DB_HOST || 'localhost',
    port: process.env.DB_PORT || 5432,
    database: process.env.DB_NAME || 'festivaldb',
    user: process.env.DB_USER || 'postgres',
    password: process.env.DB_PASSWORD || 'your_password',
    max: 20,
    idleTimeoutMillis: 30000,
    connectionTimeoutMillis: 2000,
});

// Test database connection
pool.query('SELECT NOW()', (err, res) => {
    if (err) {
        console.error('❌ Database connection failed:', err.message);
    } else {
        console.log('✓ Database connected successfully at', res.rows[0].now);
    }
});

// ============= API ROUTES =============

/**
 * GET /api/festivals
 * Retrieve all festivals
 */
app.get('/api/festivals', async (req, res) => {
    try {
        const result = await pool.query(
            'SELECT festival_id, theme, festival_year, start_date, end_date FROM Festival ORDER BY festival_year DESC'
        );
        res.json({
            success: true,
            count: result.rows.length,
            data: result.rows
        });
    } catch (error) {
        console.error('Error fetching festivals:', error);
        res.status(500).json({
            success: false,
            error: 'Failed to fetch festivals',
            message: error.message
        });
    }
});

/**
 * GET /api/festivals/:id
 * Retrieve a single festival by ID
 */
app.get('/api/festivals/:id', async (req, res) => {
    try {
        const { id } = req.params;
        const result = await pool.query(
            'SELECT festival_id, theme, festival_year, start_date, end_date FROM Festival WHERE festival_id = $1',
            [id]
        );

        if (result.rows.length === 0) {
            return res.status(404).json({
                success: false,
                error: 'Festival not found'
            });
        }

        res.json({
            success: true,
            data: result.rows[0]
        });
    } catch (error) {
        console.error('Error fetching festival:', error);
        res.status(500).json({
            success: false,
            error: 'Failed to fetch festival',
            message: error.message
        });
    }
});

/**
 * POST /api/festivals
 * Create a new festival
 */
app.post('/api/festivals', async (req, res) => {
    try {
        const { festival_id, theme, festival_year, start_date, end_date } = req.body;

        // Validation
        if (!festival_id || !theme || !festival_year || !start_date || !end_date) {
            return res.status(400).json({
                success: false,
                error: 'All fields are required'
            });
        }

        const result = await pool.query(
            'INSERT INTO Festival (festival_id, theme, festival_year, start_date, end_date) VALUES ($1, $2, $3, $4, $5) RETURNING *',
            [festival_id, theme, festival_year, start_date, end_date]
        );

        res.status(201).json({
            success: true,
            message: 'Festival created successfully',
            data: result.rows[0]
        });
    } catch (error) {
        console.error('Error creating festival:', error);

        // Handle duplicate key error
        if (error.code === '23505') {
            return res.status(409).json({
                success: false,
                error: 'Festival ID already exists'
            });
        }

        res.status(500).json({
            success: false,
            error: 'Failed to create festival',
            message: error.message
        });
    }
});

/**
 * PUT /api/festivals/:id
 * Update an existing festival
 */
app.put('/api/festivals/:id', async (req, res) => {
    try {
        const { id } = req.params;
        const { theme, festival_year, start_date, end_date } = req.body;

        // Validation
        if (!theme || !festival_year || !start_date || !end_date) {
            return res.status(400).json({
                success: false,
                error: 'All fields are required'
            });
        }

        const result = await pool.query(
            'UPDATE Festival SET theme = $1, festival_year = $2, start_date = $3, end_date = $4 WHERE festival_id = $5 RETURNING *',
            [theme, festival_year, start_date, end_date, id]
        );

        if (result.rows.length === 0) {
            return res.status(404).json({
                success: false,
                error: 'Festival not found'
            });
        }

        res.json({
            success: true,
            message: 'Festival updated successfully',
            data: result.rows[0]
        });
    } catch (error) {
        console.error('Error updating festival:', error);
        res.status(500).json({
            success: false,
            error: 'Failed to update festival',
            message: error.message
        });
    }
});

/**
 * DELETE /api/festivals/:id
 * Delete a festival
 */
app.delete('/api/festivals/:id', async (req, res) => {
    try {
        const { id } = req.params;

        const result = await pool.query(
            'DELETE FROM Festival WHERE festival_id = $1 RETURNING *',
            [id]
        );

        if (result.rows.length === 0) {
            return res.status(404).json({
                success: false,
                error: 'Festival not found'
            });
        }

        res.json({
            success: true,
            message: 'Festival deleted successfully',
            data: result.rows[0]
        });
    } catch (error) {
        console.error('Error deleting festival:', error);
        res.status(500).json({
            success: false,
            error: 'Failed to delete festival',
            message: error.message
        });
    }
});

/**
 * GET /api/stats
 * Get database statistics
 */
app.get('/api/stats', async (req, res) => {
    try {
        const totalResult = await pool.query('SELECT COUNT(*) as total FROM Festival');
        const yearResult = await pool.query('SELECT COUNT(DISTINCT festival_year) as unique_years FROM Festival');
        const latestResult = await pool.query('SELECT theme FROM Festival ORDER BY festival_year DESC LIMIT 1');

        res.json({
            success: true,
            data: {
                total_festivals: parseInt(totalResult.rows[0].total),
                unique_years: parseInt(yearResult.rows[0].unique_years),
                latest_festival: latestResult.rows[0]?.theme || 'N/A'
            }
        });
    } catch (error) {
        console.error('Error fetching stats:', error);
        res.status(500).json({
            success: false,
            error: 'Failed to fetch statistics',
            message: error.message
        });
    }
});

// ============= HEALTH CHECK =============
app.get('/api/health', (req, res) => {
    res.json({
        success: true,
        message: 'SynapseDB API is running',
        timestamp: new Date().toISOString()
    });
});

// ============= SERVE FRONTEND =============
app.get('/', (req, res) => {
    res.sendFile(path.join(__dirname, 'public', 'index.html'));
});

// ============= ERROR HANDLING =============
app.use((req, res) => {
    res.status(404).json({
        success: false,
        error: 'Route not found'
    });
});

// ============= START SERVER =============
app.listen(PORT, () => {
    console.log(`
╔════════════════════════════════════════════════╗
║    SynapseDB Festival Management System       ║
║    Server running on http://localhost:${PORT}    ║
╚════════════════════════════════════════════════╝
    `);
});

// Graceful shutdown
process.on('SIGTERM', () => {
    console.log('SIGTERM signal received: closing HTTP server');
    pool.end(() => {
        console.log('Database pool closed');
    });
});
