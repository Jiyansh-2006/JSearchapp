const JSEARCH_URL = 'https://jsearch-web.onrender.com/search';

function searchUrl(query) {
  const url = new URL(JSEARCH_URL);
  url.searchParams.set('q', query.trim());
  return url.toString();
}

chrome.runtime.onInstalled.addListener(() => {
  chrome.contextMenus.removeAll(() => {
    chrome.contextMenus.create({
      id: 'jsearch-selection',
      title: 'Search JSearch for "%s"',
      contexts: ['selection'],
    });
  });
});

chrome.contextMenus.onClicked.addListener((info) => {
  if (info.menuItemId !== 'jsearch-selection' || !info.selectionText?.trim()) return;
  chrome.tabs.create({ url: searchUrl(info.selectionText) });
});

chrome.omnibox.setDefaultSuggestion({
  description: 'Search JSearch for %s',
});

chrome.omnibox.onInputEntered.addListener((text, disposition) => {
  const url = searchUrl(text);
  if (disposition === 'currentTab') {
    chrome.tabs.update({ url });
    return;
  }
  chrome.tabs.create({ url, active: disposition !== 'newBackgroundTab' });
});
