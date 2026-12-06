const express = require('express');
const { createProxyMiddleware } = require('http-proxy-middleware');
const path = require('path');
const app = express();
app.use('/api', createProxyMiddleware({ target: process.env.BACKEND_URL || 'http://localhost:8080', changeOrigin: true }));
app.use(express.static(path.join(__dirname, 'public')));
app.get('*', (_, res) => res.sendFile(path.join(__dirname, 'public', 'index.html')));
app.listen(3000, () => console.log('Frontend: http://localhost:3000'));
