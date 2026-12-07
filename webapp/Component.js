sap.ui.define([
	"sap/ui/core/UIComponent"
], function (UIComponent) {
	"use strict";

	return UIComponent.extend("hogwarts.Component", {
		metadata: {
			manifest: "json"
		},

		init: function () {
			UIComponent.prototype.init.apply(this, arguments);
			// Initialize the router so hash-based navigation (list <-> profile) works.
			this.getRouter().initialize();
		}
	});
});
