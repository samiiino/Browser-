(function() {
    if (window.__samvexClipboardInstalled) return;
    window.__samvexClipboardInstalled = true;
    var _seq = 0;
    var _pending = window._SamvexClipboardPending || {};
    window._SamvexClipboardPending = _pending;

    function requestRead() {
        var id = 'c' + String(++_seq);
        return new Promise(function(resolve, reject) {
            _pending[id] = function(result, text) {
                delete _pending[id];
                if (result === 'granted') {
                    resolve(String(text || ''));
                } else {
                    reject(new DOMException('Clipboard read permission denied', 'NotAllowedError'));
                }
            };
            SamvexClipboardBridge.readText(id);
        });
    }

    var prevResolve = window._SamvexResolvePermission;
    window._SamvexResolvePermission = function(id, result, text) {
        var cb = _pending[String(id)];
        if (cb) { cb(result, text); return; }
        if (typeof prevResolve === 'function') prevResolve(id, result);
    };

    var clipboardPolyfill = {
        readText: requestRead,
        writeText: function(text) {
            return new Promise(function(resolve) {
                SamvexClipboardBridge.writeClipboardText(String(text || ''));
                resolve();
            });
        }
    };

    try {
        if (!navigator.clipboard) {
            Object.defineProperty(navigator, 'clipboard', {
                value: clipboardPolyfill,
                configurable: true
            });
        } else {
            var orig = navigator.clipboard;
            orig.readText = clipboardPolyfill.readText;
            if (!orig.writeText) orig.writeText = clipboardPolyfill.writeText;
        }
    } catch (e) {}
})();
