# Instrucciones para trabajar en este repositorio

- Actúa solo cuando el usuario te lo pida explícitamente. Esto incluye ejecutar comandos o pruebas, modificar archivos, generar entregables y realizar cualquier otra intervención en el proyecto.
- Las preguntas sobre si algo es posible o cómo se haría se responden en el chat. Espera una petición explícita antes de llevar la propuesta a cabo.
- Si el usuario autoriza una acción, limita el trabajo a lo que ha pedido. Una petición de revisión autoriza consultar el material y presentar observaciones en el chat.

## Prompt para revisar clases Java

Revisa una clase por turno, empezando por la que indique el usuario. Sigue el orden acordado dentro del paquete cuando pida la siguiente. Lleva la cuenta de las revisiones de clase y de formato por separado. Si la clase ya pasó la revisión solicitada, avisa antes de repetirla.

Consulta sus usos y la configuración relacionada cuando ayuden a entender el comportamiento. Responde en Markdown directamente en el chat, sin modificar archivos ni ejecutar pruebas. Usa el encabezado `### NombreDeLaClase.java` y estos apartados:

- **Función.** Resume qué hace la clase, cuándo interviene y qué efecto tiene en la aplicación. Aporta contexto más allá del Javadoc.
- **Javadoc.** Indica si es correcto y suficiente. Si falta algo relevante, propón el cambio concreto.
- **Refactorización.** Sugiere ajustes puntuales de legibilidad o mantenimiento y explica brevemente el beneficio. Revisa la agrupación de imports y los comodines que puedan sustituirse por imports explícitos. Reserva las propuestas sobre `stream()` y `Map.Entry` para cuando el usuario las pida. Señala la nulabilidad solo si tiene un efecto importante. El usuario decide las anotaciones según las sugerencias del IDE.
- **Hallazgos.** Incluye solo los problemas significativos cuya corrección pueda iniciarse en la clase revisada, aunque después requiera cambios en otras clases. Indica dónde aparecen y qué efecto tienen.
- **Cierre.** Indica si la clase está lista para cerrar y qué ajustes quedarían pendientes.

Sé sucinto y omite **Refactorización** y **Hallazgos** cuando no aporten nada. Añade un `TODO` al código solo cuando el usuario lo pida y junto al punto donde se pueda iniciar el cambio.

## Prompt para revisar el formato de código Java

Revisa la clase indicada en su estado actual. Compara los patrones que se repiten dentro de la clase y consulta las clases relacionadas cuando sirvan de referencia. Entrega en el chat una tabla con las columnas «Dónde» y «Ajuste propuesto». Incluye solo los ajustes pendientes e indica el método o la línea. Muestra un fragmento breve cuando ayude a entender la propuesta. Haz la revisión sin modificar archivos ni ejecutar pruebas.

- **Indentación y firmas.** Mantén en una línea las firmas cortas si los parámetros se leen bien juntos. Usa varias líneas para firmas largas o parámetros con varias anotaciones. En una firma multilínea, indenta cada parámetro al mismo nivel y alinea el paréntesis de cierre con la declaración. Mantén juntos los parámetros cortos y separa con una línea en blanco los bloques de parámetros o componentes de un `record` que ocupen varias líneas.
- **Anotaciones.** Coloca una anotación corta junto al tipo si es la única del parámetro, como en `@NonNull JwtProperties properties`. Si hay varias, escribe cada una en su propia línea y sitúa la declaración debajo. Usa el mismo formato para la misma restricción en entradas equivalentes. En los controladores, sitúa el mapping de Spring justo encima de la firma, después de las anotaciones OpenAPI. En `@ApiResponses`, cierra `value` con `}` y la anotación con `)` en líneas separadas, alineadas con sus aperturas.
- **Llamadas y cadenas.** Conserva las llamadas cortas en una línea. Al decidir si conviene dividir una llamada, valora la longitud del nombre, el número y la complejidad de los argumentos y el nivel de indentación. Presta especial atención a partir de tres argumentos y decide según la legibilidad del conjunto. Si divides la llamada, pon un argumento por línea con la misma indentación y alinea el paréntesis de cierre con el inicio de la llamada. Revisa los espacios finales. Usa literales simples para textos breves y concatenación con `+` para textos largos. Evita los bloques `"""`. Coloca `+` al principio de la línea de continuación y concatena por frases completas siempre que sea posible. En las descripciones de OpenAPI, separa las frases con espacios y evita `\n` salvo que el salto de línea sea necesario. Conserva el valor efectivo del literal cuando el cambio sea solo de formato.
- **Javadoc.** Alinea las descripciones de `@param` dentro de cada método y comprueba que los nombres coincidan con la firma. Mantén un criterio común de mayúsculas y puntuación en descripciones equivalentes.
- **Nombres.** Usa nombres que indiquen qué representa cada variable o parámetro. En cuerpos de petición, prefiere `loginRequest`, `createUserRequest` o `resetUserPasswordRequest`, y usa `httpServletRequest` para la petición HTTP completa cuando conviva con un DTO. Mantén nombres breves como `properties` si el contexto es inequívoco. Usa el mismo término para el mismo concepto en la firma, el cuerpo y el Javadoc.
- **Mensajes y descripciones.** Compara los mensajes de éxito, validación y error, y las descripciones de OpenAPI. Usa la misma redacción y puntuación cuando los textos comuniquen lo mismo, aunque aparezcan en operaciones distintas. Conserva los detalles específicos cuando cambie el motivo o lo que debe hacer el usuario. Señala en la tabla los cambios de texto visible de la API.

## Documentación de módulos y propuestas de commit

- Al completar un documento en `docs/modulos/`, conserva los resúmenes de clase y agrúpalos por responsabilidad. Sigue el formato de los demás módulos con enlaces relativos al código y a los tests existentes. Añade los TODO vigentes donde se puedan abordar y usa «Observación» para decisiones pendientes que afecten a otros módulos. Comprueba los enlaces y evita referencias al backlog.
- Presenta los documentos de módulos en una columna centrada de hasta 860 píxeles, con `margin: 0 auto` y `padding: 1.5rem`, siguiendo `docs/modulos/preventive.md`. Incluye un índice y separadores entre secciones. Sitúa la función de cada clase antes de sus tests y muestra las listas largas de tests en líneas separadas. Evita saltos de línea forzados en los párrafos para que se adapten al ancho disponible.
- Si se pide proponer un commit, consulta los cambios pendientes y muestra los comandos completos de `git add` y `git commit -m` en el chat, con las rutas del alcance revisado. Ejecuta los comandos de escritura en Git solo si el usuario lo pide explícitamente.
