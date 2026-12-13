var exec = require('cordova/exec');

var OverlayPlugin = {
  checkPermission: function (success, error) {
    exec(success, error, 'OverlayPlugin', 'checkPermission', []);
  },
  requestPermission: function (success, error) {
    exec(success, error, 'OverlayPlugin', 'requestPermission', []);
  },
  start: function (success, error) {
    exec(success, error, 'OverlayPlugin', 'start', []);
  },
  stop: function (success, error) {
    exec(success, error, 'OverlayPlugin', 'stop', []);
  }
};

module.exports = OverlayPlugin;
