const fs = require('fs');

// 1. Đọc nội dung file SQL
const sql = fs.readFileSync('hibernate-tables-final.sql', 'utf8');

// 2. Dùng Regex để tìm tất cả các chữ đứng sau "create table"
const regex = /create table ["`]?([a-zA-Z0-9_]+)["`]?/ig;
const matches = [...sql.matchAll(regex)];

// 3. Trích xuất tên bảng và bọc trong dấu nháy đơn, phẩy
const tableNames = matches.map(m => `      '${m[1]}'`).join(',\n');

// 4. In ra màn hình hoặc ghi ra file mới
console.log(tableNames);
fs.writeFileSync('danh_sach_bang_da_loc.txt', tableNames);
console.log('\n✅ Đã trích xuất xong! Hãy mở file danh_sach_bang_da_loc.txt để copy.');