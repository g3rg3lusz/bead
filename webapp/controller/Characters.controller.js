sap.ui.define([
	"sap/ui/core/mvc/Controller",
	"sap/ui/model/json/JSONModel",
	"hogwarts/model/formatter"
], function (Controller, JSONModel, formatter) {
	"use strict";

	return Controller.extend("hogwarts.controller.Characters", {
		formatter: formatter,

		onInit: function () {
			// View-local state model driving the whole screen.
			this._oState = new JSONModel({
				houses: [],        // filled from /api/meta
				characters: [],
				page: 1,
				pageSize: "20",
				total: 0,
				totalPages: 1,
				totalText: "",
				pageInfoText: "",
				search: "",
				selectedHouses: []
			});
			this.getView().setModel(this._oState, "view");

			this._loadMeta();
			this._loadCharacters();
		},

		_loadMeta: function () {
			var that = this;
			fetch("/api/meta")
				.then(function (r) { return r.json(); })
				.then(function (meta) {
					that._oState.setProperty("/houses", meta.houses || []);
				})
				.catch(function () { /* non-fatal; houses just stay empty */ });
		},

		// Build the query string from current state and fetch a page.
		_loadCharacters: function () {
			var s = this._oState.getData();
			var params = new URLSearchParams();
			params.set("page", s.page);
			params.set("page_size", s.pageSize);
			if (s.search) { params.set("search", s.search); }
			if (s.selectedHouses && s.selectedHouses.length) {
				params.set("houses", s.selectedHouses.join(","));
			}

			var oList = this.byId("characterList");
			oList.setBusy(true);

			var that = this;
			fetch("/api/characters?" + params.toString())
				.then(function (r) { return r.json(); })
				.then(function (res) {
					that._oState.setProperty("/characters", res.data || []);
					that._oState.setProperty("/page", res.meta.page);
					that._oState.setProperty("/pageSize", String(res.meta.page_size));
					that._oState.setProperty("/total", res.meta.total_records);
					that._oState.setProperty("/totalPages", res.meta.total_pages);
					that._updateFooterTexts();
				})
				.catch(function (err) {
					that._oState.setProperty("/characters", []);
					that._oState.setProperty("/total", 0);
					that._oState.setProperty("/totalPages", 1);
					// eslint-disable-next-line no-console
					console.error("Failed to load characters", err);
				})
				.finally(function () { oList.setBusy(false); });
		},

		// i18n footer strings are built here (formatters have no access to the controller's models).
		_updateFooterTexts: function () {
			var bundle = this.getView().getModel("i18n").getResourceBundle();
			var s = this._oState.getData();
			this._oState.setProperty("/totalText", bundle.getText("totalRecords", [s.total || 0]));
			this._oState.setProperty("/pageInfoText", bundle.getText("pageInfo", [s.page || 1, s.totalPages || 1]));
		},

		// --- event handlers -----------------------------------------------

		onSearch: function (oEvent) {
			this._oState.setProperty("/search", oEvent.getParameter("query") || "");
			this._oState.setProperty("/page", 1);
			this._loadCharacters();
		},

		onSearchLive: function (oEvent) {
			// Debounce live typing.
			var sValue = oEvent.getParameter("newValue") || "";
			if (this._searchTimer) { clearTimeout(this._searchTimer); }
			var that = this;
			this._searchTimer = setTimeout(function () {
				that._oState.setProperty("/search", sValue);
				that._oState.setProperty("/page", 1);
				that._loadCharacters();
			}, 350);
		},

		onHouseFilterChange: function (oEvent) {
			var aKeys = this.byId("houseFilter").getSelectedKeys();
			this._oState.setProperty("/selectedHouses", aKeys);
			this._oState.setProperty("/page", 1);
			this._loadCharacters();
		},

		onPageSizeChange: function () {
			this._oState.setProperty("/page", 1);
			this._loadCharacters();
		},

		onPrev: function () {
			var p = this._oState.getProperty("/page");
			if (p > 1) { this._oState.setProperty("/page", p - 1); this._loadCharacters(); }
		},

		onNext: function () {
			var p = this._oState.getProperty("/page");
			var tp = this._oState.getProperty("/totalPages");
			if (p < tp) { this._oState.setProperty("/page", p + 1); this._loadCharacters(); }
		},

		onCharacterPress: function (oEvent) {
			var oCtx = oEvent.getSource().getBindingContext("view");
			var sId = oCtx.getProperty("id") || oCtx.getProperty("slug");
			this.getOwnerComponent().getRouter().navTo("profile", {
				characterId: encodeURIComponent(sId)
			});
		}
	});
});
