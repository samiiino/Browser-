(function() {
    if (window.__samvexNotifInstalled) return;
    window.__samvexNotifInstalled = true;
    var _seq = 0;
    var _pending = {};
    function SamvexNotification(title, options) {
        if (!(this instanceof SamvexNotification)) return;
        options = options || {};
        SamvexNotificationBridge.postNotification(
            String(title || ''),
            String(options.body || ''),
            String(options.tag || '')
        );
    }
    SamvexNotification.prototype.close = function() {};
    Object.defineProperty(SamvexNotification, 'permission', {
        get: function() {
            return SamvexNotificationBridge.getPermissionState(String(window.location.hostname || ''));
        },
        configurable: true
    });
    SamvexNotification.requestPermission = function(callback) {
        var id = String(++_seq);
        return new Promise(function(resolve) {
            _pending[id] = function(result) {
                delete _pending[id];
                if (typeof callback === 'function') callback(result);
                resolve(result);
            };
            SamvexNotificationBridge.requestPermission(id);
        });
    };
    window._SamvexResolvePermission = function(id, result) {
        var cb = _pending[String(id)];
        if (cb) cb(result);
    };
    window.Notification = SamvexNotification;
})();
