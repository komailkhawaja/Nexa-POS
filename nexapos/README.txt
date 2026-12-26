Nexa POS API
1. Copy this folder (nexapos) into htdocs (XAMPP) or www (WAMP/Laragon).
2. Start Apache. Test: http://localhost/nexapos/products.php  -> []
3. Emulator uses http://10.0.2.2/nexapos/ ; real phone uses http://<PC IP>/nexapos/
   (change api_base_url in res/values/strings.xml).
4. data.json must be writable by Apache.

---- Phase 4 additions ----
branches.php  GET: shop branches for the Shop Location map (data.json > "branches").
help.html     Help page loaded by the HelpActivity WebView.
