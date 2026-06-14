document.addEventListener("DOMContentLoaded", () => {
  const floatingHelpBtn = document.getElementById("floating-help-btn");
  const helpDrawer = document.getElementById("help-drawer");
  const helpCloseBtn = document.getElementById("help-close-btn");
  const helpSearchInput = document.getElementById("help-search-input");
  const helpResults = document.getElementById("help-results");

  if (floatingHelpBtn && helpDrawer) {
    floatingHelpBtn.addEventListener("click", () => {
      helpDrawer.classList.toggle("active");
    });
  }

  if (helpCloseBtn && helpDrawer) {
    helpCloseBtn.addEventListener("click", () => {
      helpDrawer.classList.remove("active");
    });
  }

  let debounceTimer;
  if (helpSearchInput) {
    helpSearchInput.addEventListener("input", () => {
      clearTimeout(debounceTimer);
      const query = helpSearchInput.value.trim();
      
      if (!query) {
        helpResults.innerHTML = '<p class="muted" style="color: var(--text-muted); font-size: 0.85rem;">Search registration instructions, credential requirements, and workflow policies.</p>';
        return;
      }

      debounceTimer = setTimeout(async () => {
        try {
          helpResults.innerHTML = '<p class="muted" style="color: var(--text-muted); font-size: 0.85rem;">Searching help articles...</p>';
          
          const response = await apiRequest(`/registration/help/search?query=${encodeURIComponent(query)}`);
          
          if (!response || response.length === 0) {
            helpResults.innerHTML = '<p class="muted" style="color: var(--text-muted); font-size: 0.85rem;">No answers found for your query. Try something else.</p>';
            return;
          }

          helpResults.innerHTML = response.map(item => `
            <div class="help-item">
              <div class="help-question">${escapeHTML(item.question)}</div>
              <div class="help-answer">${escapeHTML(item.answer)}</div>
              <div class="help-similarity">Score: ${(item.similarity * 100).toFixed(1)}%</div>
            </div>
          `).join("");

        } catch (error) {
          console.error("Help search failed:", error);
          helpResults.innerHTML = `<p class="status-text status-error" style="font-size: 0.85rem;">Search error: ${escapeHTML(error.message)}</p>`;
        }
      }, 300);
    });
  }

  function escapeHTML(str) {
    return str.replace(/[&<>'"]/g, 
      tag => ({
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        "'": '&#39;',
        '"': '&quot;'
      }[tag] || tag)
    );
  }
});
