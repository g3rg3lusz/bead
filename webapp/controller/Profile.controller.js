sap.ui.define([
	"sap/ui/core/mvc/Controller",
	"sap/ui/model/json/JSONModel",
	"sap/ui/core/routing/History",
	"hogwarts/model/formatter"
], function (Controller, JSONModel, History, formatter) {
	"use strict";

	var CPI_BASE_URL = "";
	var CPI_AUTH_HEADER = "";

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
			var oSelectedModel = this.getOwnerComponent().getModel("selectedCharacter");
			var oCharacter = oSelectedModel ? oSelectedModel.getData() : {};
			this._oState.setProperty("/character", oCharacter || {});
		},

		_loadBooks: function (sId) {
			var that = this;
			this._oState.setProperty("/books", []);
			this._oState.setProperty("/booksError", false);
			this._oState.setProperty("/booksMessage", "");
			this._oState.setProperty("/booksBusy", true);

			var oHeaders = CPI_AUTH_HEADER ? { Authorization: CPI_AUTH_HEADER } : {};
			fetch(CPI_BASE_URL + "/http/characters/" + sId + "/books", { headers: oHeaders })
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
