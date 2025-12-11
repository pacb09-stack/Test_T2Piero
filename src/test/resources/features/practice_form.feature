# Este archivo define las funcionalidades de prueba para el formulario de registro de DemoQA.
@Formulario
Feature: Registro de Estudiantes en Practice Form de DemoQA

  Como usuario del sitio DemoQA
  Quiero completar el formulario de práctica
  Para validar el registro exitoso o la validación de errores.

  # a) Escenario 1 - Registro exitoso con campos obligatorios
  @Obligatorios
  Scenario: 1. Registro exitoso completando solo los campos obligatorios
    Given que el usuario esta en la pagina de registro "https://demoqa.com/automation-practice-form"
    When el usuario ingresa sus datos obligatorios
      | firstName | lastName | gender | mobileNumber |
      | Juan | Perez | Male | 9876543210 |
    And el usuario hace click en el boton Submit
    Then el registro debe mostrar la ventana de confirmacion con el mensaje "Thanks for submitting the form"

  # b) Escenario 2 - Registro con campos adicionales
  @CamposAdicionales
  Scenario: 2. Registro exitoso completando todos los campos (obligatorios y adicionales)
    Given que el usuario esta en la pagina de registro "https://demoqa.com/automation-practice-form"
    When el usuario ingresa sus datos completos
      | firstName | lastName | email | gender | mobileNumber | currentAddress | hobbies |
      | Ana | Gomez | ana.gomez@test.com | Female | 9123456789 | Calle Principal #123 | Reading |
    And el usuario hace click en el boton Submit
    Then el registro debe mostrar la ventana de confirmacion con el mensaje "Thanks for submitting the form"
    And los datos de "Ana Gomez" deben ser validados en la tabla de confirmacion

  # c) Escenario 3 - Validación de formulario incompleto (campos obligatorios faltantes)
  @Incompleto
  Scenario: 3. Validacion de errores al intentar registrar un formulario incompleto
    Given que el usuario esta en la pagina de registro "https://demoqa.com/automation-practice-form"
    When el usuario ingresa unicamente el campo "Email" con valor "prueba@error.com"
    And el usuario hace click en el boton Submit
    Then el formulario debe permanecer visible
    And el campo "First Name" debe mostrar un borde de error (rojo)