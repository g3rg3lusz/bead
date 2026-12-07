sap.ui.define([], function () {
	"use strict";

	var HOUSE_STATE = {
		Gryffindor: "Error",   // red-ish
		Slytherin: "Success",  // green
		Hufflepuff: "Warning", // yellow
		Ravenclaw: "Information" // blue
	};

	return {
		// null/empty -> em dash
		orDash: function (value) {
			if (value === null || value === undefined || value === "") {
				return "—";
			}
			return value;
		},

		// Colour the house ObjectStatus by house.
		houseState: function (house) {
			return HOUSE_STATE[house] || "None";
		},

		// Fallback avatar when the character has no image.
		imageOrDefault: function (src) {
			return src || "https://static.wikia.nocookie.net/harrypotter/images/0/0a/Hogwarts_crest.png";
		}
	};
});
