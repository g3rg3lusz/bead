sap.ui.define([
	"sap/ui/core/mvc/Controller",
	"sap/ui/model/json/JSONModel",
	"sap/ui/core/routing/History",
	"hogwarts/model/formatter"
], function (Controller, JSONModel, History, formatter) {
	"use strict";

	return Controller.extend("hogwarts.controller.Profile", {
		formatter: formatter,

		onInit: function () {
			this._oState = new JSONModel({
				character: {},
				books: [],
				booksBusy: false,
				booksError: false,
				booksMessage: ""
			});
			this.getView().setModel(this._oState, "view");

			this.getOwnerComponent().getRouter()
				.getRoute("profile")
				.attachPatternMatched(this._onRouteMatched, this);
		},

		_onRouteMatched: function (oEvent) {
			var sId = oEvent.getParameter("arguments").characterId;
			this._loadCharacter(sId);
			this._loadBooks(sId);
		},

		_loadCharacter: function (sId) {
			var oPage = this.byId("profilePage");
			oPage.setBusy(true);
			var that = this;
			fetch("/api/characters/" + sId)
				.then(function (r) { return r.json(); })
				.then(function (res) {
					that._oState.setProperty("/character", res.data || {});
				})
				.catch(function (err) {
					// eslint-disable-next-line no-console
					console.error("Failed to load character", err);
				})
				.finally(function () { oPage.setBusy(false); });
		},

		// Flow 4: ask the backend (Gemini -> Hogwarts /books) for book appearances.
		_loadBooks: function (sId) {
			var that = this;
			this._oState.setProperty("/books", []);
			this._oState.setProperty("/booksError", false);
			this._oState.setProperty("/booksMessage", "");
			this._oState.setProperty("/booksBusy", true);

			fetch("/api/characters/" + sId + "/books")
				.then(function (r) {
					return r.json().then(function (body) { return { ok: r.ok, body: body }; });
				})
				.then(function (res) {
					if (res.ok) {
						that._oState.setProperty("/books", res.body.data || []);
					} else {
						var bundle = that.getView().getModel("i18n").getResourceBundle();
						var msg = res.body && res.body.error === "gemini_not_configured"
							? bundle.getText("geminiNotConfigured")
							: (res.body && res.body.message) || bundle.getText("booksError");
						that._oState.setProperty("/booksError", true);
						that._oState.setProperty("/booksMessage", msg);
					}
				})
				.catch(function () {
					var bundle = that.getView().getModel("i18n").getResourceBundle();
					that._oState.setProperty("/booksError", true);
					that._oState.setProperty("/booksMessage", bundle.getText("booksError"));
				})
				.finally(function () { that._oState.setProperty("/booksBusy", false); });
		},

		onBack: function () {
			var sPrev = History.getInstance().getPreviousHash();
			if (sPrev !== undefined) {
				window.history.go(-1);
			} else {
				this.getOwnerComponent().getRouter().navTo("characters", {}, true);
			}
		}
	});
});
