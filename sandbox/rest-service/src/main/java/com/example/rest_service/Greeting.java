package com.example.rest_service;

/**
 * Représente la réponse renvoyée par l'API.
 *
 * Un "record" (Java 16+) est une classe faite uniquement pour transporter des données.
 * En une ligne, Java génère automatiquement :
 *  - un constructeur Greeting(long id, String content),
 *  - les méthodes de lecture id() et content(),
 *  - equals(), hashCode() et toString().
 * Les valeurs ne peuvent plus être modifiées après la création : l'objet est "immuable".
 *
 * Quand le contrôleur renvoie un Greeting, Spring utilise la bibliothèque Jackson
 * pour le convertir automatiquement en JSON :
 *     {"id": 1, "content": "Hello, Ghania!"}
 * Les noms des champs JSON viennent directement des noms des composants du record.
 *
 * @param id      numéro unique de la salutation (1, 2, 3...)
 * @param content texte du message, par exemple "Hello, Ghania!"
 */
public record Greeting(long id, String content) { }