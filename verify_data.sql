USE online_mall;
SELECT '--- CATEGORIES ---' as marker;
SELECT id, name FROM categories;
SELECT '--- PRODUCT COUNTS PER CATEGORY ---' as marker;
SELECT c.id, c.name, COUNT(p.id) as count 
FROM categories c 
LEFT JOIN products p ON c.id = p.category_id 
GROUP BY c.id, c.name;
SELECT '--- SAMPLE PRODUCTS ---' as marker;
SELECT id, name, category_id, status FROM products LIMIT 5;
