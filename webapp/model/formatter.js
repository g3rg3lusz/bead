sap.ui.define([], function () {
	"use strict";

	var HOUSE_STATE = {
		Gryffindor: "Error",
		Slytherin: "Success",
		Hufflepuff: "Warning",
		Ravenclaw: "Information"
	};

	return {
		orDash: function (value) {
			if (value === null || value === undefined || value === "") {
				return "—";
			}
			return value;
		},

		houseState: function (house) {
			return HOUSE_STATE[house] || "None";
		},

		imageOrDefault: function (src) {
			return src || "https://static.wikia.nocookie.net/harrypotter/images/0/0a/Hogwarts_crest.png";
		}
	};
});
