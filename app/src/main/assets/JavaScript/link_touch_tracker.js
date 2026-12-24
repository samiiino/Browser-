(function() {
    if (window.__samvexLinkTrackerInstalled) return;
    window.__samvexLinkTrackerInstalled = true;
    window.__samvexLastTouchedLinkText = '';
    document.addEventListener('touchstart', function(e) {
        var el = e.target;
        while (el) {
            if (el.tagName === 'A') {
                window.__samvexLastTouchedLinkText = (el.textContent || '').trim().replace(/\s+/g, ' ').substring(0, 200);
                return;
            }
            el = el.parentElement;
        }
    }, true);
})();
