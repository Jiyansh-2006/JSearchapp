const form = document.getElementById('search-form');
const queryInput = document.getElementById('query');

form.addEventListener('submit', (event) => {
  event.preventDefault();
  const query = queryInput.value.trim();
  if (!query) {
    queryInput.focus();
    return;
  }

  const searchUrl = new URL('https://jsearch-web.onrender.com/search');
  searchUrl.searchParams.set('q', query);
  chrome.tabs.create({ url: searchUrl.toString() });
});
