## CONTEXT.md - Gestor de Armaduras de Monster Hunter Wilds

1. Descripción del proyecto

Gestor de Armaduras de Monster Hunter Wilds es un proyecto de carácter educativo cuyo objetivo es desarrollar una aplicación que permita gestionar, consultar y organizar información relacionada con las armaduras del videojuego Monster Hunter Wilds.

La aplicación pretende ofrecer una herramienta que facilite la consulta de información sobre las distintas piezas de equipamiento disponibles en el juego, así como sus características y propiedades.

El proyecto se desarrollará como parte del aprendizaje del módulo profesional de Acceso a Datos, perteneciente al CFGS de Desarrollo de Aplicaciones Multiplataforma (DAM).

Además, servirá como entorno de experimentación y aprendizaje en el uso de herramientas de inteligencia artificial aplicadas al desarrollo de software.

2. Objetivos del proyecto

El proyecto tiene dos objetivos formativos principales.

2.1. Aprendizaje de Acceso a Datos

Utilizar el desarrollo de una aplicación funcional para poner en práctica los conceptos estudiados en la asignatura.

Entre los posibles objetivos de aprendizaje se encuentran:

Modelado y estructuración de información.
Diseño y gestión de bases de datos.
Operaciones de consulta, inserción, modificación y eliminación de datos (CRUD).
Persistencia y recuperación de información.
Relaciones entre entidades.
Integración de una aplicación con un sistema de almacenamiento.
Importación y exportación de información.
Tratamiento de datos procedentes de diferentes fuentes.
Aplicación de mecanismos de validación y gestión de errores.

La selección de tecnologías y mecanismos concretos de persistencia podrá evolucionar durante el desarrollo.

2.2. Aprendizaje del uso de inteligencia artificial

El proyecto también pretende servir como experiencia práctica en el uso de asistentes de inteligencia artificial durante el ciclo de desarrollo de software.

Se busca experimentar con su utilización para:

Analizar requisitos y definir funcionalidades.
Diseñar modelos de datos y estructuras de información.
Proponer arquitecturas y soluciones técnicas.
Generar y revisar código.
Detectar errores y proponer correcciones.
Elaborar documentación técnica.
Investigar tecnologías y resolver dudas.
Refactorizar y mejorar implementaciones existentes.

La inteligencia artificial debe entenderse como una herramienta de apoyo al aprendizaje y al desarrollo, no como un sustituto de la comprensión de los conceptos implementados.

Las soluciones propuestas por estos asistentes deberán ser revisadas, comprendidas y validadas antes de incorporarse al proyecto.

3. Contexto funcional

La aplicación estará centrada en la información relativa a las armaduras de Monster Hunter Wilds.

El concepto principal será el equipamiento del cazador y sus diferentes piezas, permitiendo organizar y consultar sus características.

Entre los elementos de información que podrían formar parte del sistema se encuentran:

Piezas de armadura.
Conjuntos de armadura.
Información de defensa.
Resistencias elementales.
Habilidades asociadas al equipamiento.
Ranuras y posibilidades de personalización.
Materiales necesarios para la fabricación.
Información adicional relevante para la comparación y organización del equipamiento.

El alcance funcional definitivo se irá concretando conforme avance el proyecto y se identifiquen nuevas necesidades.

No se pretende reproducir necesariamente todas las funcionalidades de otras herramientas existentes, sino construir una aplicación propia que permita trabajar con información estructurada y aplicar los conocimientos de Acceso a Datos.

4. Alcance y evolución

El proyecto tendrá un desarrollo incremental.

Se priorizará disponer de una base funcional sobre la que incorporar nuevas características progresivamente.

Las funcionalidades podrán evolucionar desde operaciones básicas de consulta y gestión de información hasta herramientas más elaboradas de organización, filtrado y comparación de armaduras.

No se considera cerrado el alcance inicial del proyecto.

Las decisiones sobre interfaz, arquitectura, tecnologías, fuentes de datos y funcionalidades específicas podrán modificarse durante su desarrollo.

El proyecto se ha dividido en 8 fases de desarrollo, más un trabajo de empaquetado pendiente que podría formalizarse como una novena fase si se decide. Para saber qué fases se han completado y cuáles están pendientes, se puede consultar el archivo de seguimiento de fases: FASES_DESARROLLO.md.

5. Contexto tecnológico

El proyecto pertenece al ámbito académico del CFGS de Desarrollo de Aplicaciones Multiplataforma.

Por tanto, las decisiones tecnológicas deberán favorecer el aprendizaje de los conceptos propios del ciclo formativo, especialmente los relacionados con Acceso a Datos.

Java constituye el lenguaje de referencia dentro del contexto académico del repositorio, aunque la tecnología definitiva y las herramientas auxiliares podrán determinarse o modificarse según las necesidades del proyecto.

Se podrán explorar diferentes mecanismos de persistencia, formatos de intercambio de información y herramientas de desarrollo siempre que aporten valor al aprendizaje.

No se deben asumir versiones, frameworks, sistemas gestores de bases de datos ni dependencias hasta que hayan sido definidos explícitamente. En la actualidad el stack definitivo es Java 21, Maven, SQLite, Gson 2.15.0, SQLite JDBC 3.54.1.0, JUnit 5.11.4 y Maven Surefire 3.5.4; las versiones vigentes están recogidas en `pom.xml` y su evolución en `FASES_DESARROLLO.md`. Cualquier cambio de dependencias o del build requiere aprobación previa.

6. Fuentes de información y tratamiento de datos

La información utilizada por la aplicación estará relacionada con el contenido de Monster Hunter Wilds.

Dicha información se obtendrá de una API de terceros. Enlace: https://wilds.mhdb.io/

Documentación de la API: https://docs.wilds.mhdb.io/

Durante el desarrollo se podrán estudiar distintas formas de obtener, estructurar, transformar y almacenar dicha información.

Se deberá prestar especial atención a:

La consistencia de los datos.
La identificación de entidades y sus relaciones.
La validación de la información incorporada.
La prevención de duplicidades.
La trazabilidad de las fuentes utilizadas.
La facilidad de actualización de los datos.

La aplicación deberá mantener una separación razonable entre la información original, los mecanismos de persistencia y la lógica que utiliza esos datos.

Siempre que se utilicen fuentes externas, se procurará respetar sus condiciones de uso y atribución.

7. Criterios de desarrollo

El desarrollo deberá seguir criterios de simplicidad, claridad y mantenibilidad.

Se tendrán en cuenta las siguientes directrices:

Priorizar código legible y comprensible.
Mantener una separación lógica de responsabilidades.
Evitar complejidad innecesaria.
Utilizar nombres descriptivos para clases, métodos y variables.
Gestionar adecuadamente las excepciones.
Evitar duplicaciones innecesarias.
Mantener las dependencias justificadas y controladas.
Documentar las decisiones técnicas relevantes.
Favorecer una evolución progresiva de la aplicación.

Las decisiones arquitectónicas deberán estar justificadas por las necesidades reales del proyecto y no por la aplicación indiscriminada de patrones o tecnologías.

8. Instrucciones para asistentes de inteligencia artificial

Cualquier asistente de IA que participe en el desarrollo deberá considerar este documento como contexto general del proyecto.

Deberá seguir estas pautas:

Analizar el código y la estructura existente antes de proponer modificaciones.
No asumir funcionalidades que todavía no hayan sido definidas.
No introducir tecnologías o dependencias sin una justificación previa.
Priorizar soluciones didácticas que permitan comprender los conceptos implementados.
Explicar las decisiones técnicas cuando sea relevante para el aprendizaje.
Evitar modificar funcionalidades ajenas a la tarea solicitada.
Respetar las convenciones y la arquitectura que se hayan establecido.
Señalar posibles problemas, limitaciones o alternativas cuando corresponda.
No presentar como verificados datos del videojuego que no hayan sido contrastados.
Diferenciar claramente entre requisitos confirmados, propuestas y decisiones pendientes.
Pedir autorización explícita antes de ejecutar comandos de terminal o Git y antes de modificar `pom.xml`, el esquema de la base de datos o archivos de configuración.
Enfoque educativo

Las soluciones generadas mediante IA deben servir para aprender.

Por ello, se dará prioridad a comprender:

Por qué se utiliza una determinada tecnología.
Cómo se estructura la información.
Cómo se relacionan los distintos componentes.
Cómo se implementa la persistencia.
Qué alternativas existen y qué ventajas e inconvenientes presentan.

El objetivo no es únicamente conseguir que la aplicación funcione, sino comprender cómo y por qué funciona.

9. Filosofía del proyecto

Este proyecto debe entenderse como un ejercicio de aprendizaje y experimentación continua.

No se busca desarrollar desde el primer momento una aplicación definitiva ni establecer una arquitectura cerrada.

Se pretende construir progresivamente una herramienta útil, aprovechando un contexto temático de interés para poner en práctica los conocimientos adquiridos en Acceso a Datos y explorar las posibilidades de la inteligencia artificial como herramienta de desarrollo.

Los principales criterios de éxito serán:

Aplicar correctamente los conceptos de Acceso a Datos.
Conseguir una gestión coherente y estructurada de la información.
Desarrollar una aplicación funcional y ampliable.
Comprender las tecnologías y decisiones utilizadas.
Aprender a utilizar la IA de forma crítica y productiva durante el desarrollo.

Este documento es una referencia viva del proyecto. Podrá modificarse y ampliarse conforme se definan nuevos requisitos, se tomen decisiones tecnológicas y evolucione la aplicación.

10. Anexo: estado y decisiones técnicas

Este apartado resume las decisiones estables del proyecto. El detalle cronológico y las verificaciones se mantienen en `FASES_DESARROLLO.md`.

- **Estado**: fases 1 a 8 completadas en lo referido a implementación y pruebas; empaquetado ejecutable pendiente. La cobertura mínima y la convención de logging siguen sin cerrarse.
- **Arquitectura**: capas `config`, `domain`, `dao`, `api`, `sync`, `service` y `ui`. Las interfaces DAO aíslan JDBC; la interfaz de usuario trabaja con casos de uso y DTOs `record`, sin exponer entidades de dominio ni conexiones directas.
- **Persistencia**: SQLite con esquema canónico más tablas `*_i18n` para español e inglés, claves primarias basadas en el `id` de la API, foreign keys activadas, upserts por identificador y relaciones reemplazadas por agregado. `sync_metadata` registra versión, estado y mensaje por endpoint e idioma.
- **Sincronización**: orden impuesto por dependencias, transacción por endpoint con ambas localizaciones, omisión de pasos ya actualizados para la misma versión, opción de forzar y parada ante el primer fallo. La API no provoca borrados en la base local.
- **Pruebas**: JUnit 5 y Surefire, con bases temporales `@TempDir`, un `SyncDao` falso, servidor HTTP local y fixtures JSON. La suite no consulta la API real; las comprobaciones contra datos en vivo son manuales y ajenas a `mvn test`.
- **Limitaciones actuales**: sin caché en memoria, sin búsqueda por material, sin empaquetado ejecutable y sin decoraciones. El diseño permite incorporarlas más adelante sin alterar los contratos de servicio.