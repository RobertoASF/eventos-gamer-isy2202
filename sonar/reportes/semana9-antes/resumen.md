# Resumen del analisis de SonarQube

## eventos-gamer-web

Quality Gate: **ERROR**

- falla `reliability_rating`: 3 (GT 1)

Medidas: coverage 92.3, duplicated_lines_density 0.0, ncloc 4287, reliability_rating 3.0, security_rating 1.0, sqale_rating 1.0

| Tipo | BLOCKER | CRITICAL | MAJOR | MINOR | INFO | Total |
|---|---|---|---|---|---|---|
| VULNERABILITY | 0 | 0 | 0 | 0 | 0 | 0 |
| BUG | 0 | 0 | 3 | 0 | 0 | 3 |
| CODE_SMELL | 0 | 0 | 0 | 0 | 0 | 0 |

Security Hotspots: 0 (revisados 0), por prioridad {}


## eventos-gamer-ms-usuarios

Quality Gate: **OK**


Medidas: coverage 99.0, duplicated_lines_density 0.0, ncloc 1284, reliability_rating 1.0, security_rating 1.0, sqale_rating 1.0

| Tipo | BLOCKER | CRITICAL | MAJOR | MINOR | INFO | Total |
|---|---|---|---|---|---|---|
| VULNERABILITY | 0 | 0 | 0 | 0 | 0 | 0 |
| BUG | 0 | 0 | 0 | 0 | 0 | 0 |
| CODE_SMELL | 0 | 0 | 2 | 0 | 0 | 2 |

Security Hotspots: 0 (revisados 0), por prioridad {}


## eventos-gamer-ms-eventos

Quality Gate: **ERROR**

- falla `reliability_rating`: 4 (GT 1)
- falla `critical_violations`: 1 (GT 0)

Medidas: coverage 98.7, duplicated_lines_density 1.7, ncloc 2587, reliability_rating 4.0, security_rating 1.0, sqale_rating 1.0

| Tipo | BLOCKER | CRITICAL | MAJOR | MINOR | INFO | Total |
|---|---|---|---|---|---|---|
| VULNERABILITY | 0 | 0 | 0 | 0 | 0 | 0 |
| BUG | 0 | 1 | 0 | 0 | 0 | 1 |
| CODE_SMELL | 0 | 0 | 0 | 0 | 0 | 0 |

Security Hotspots: 0 (revisados 0), por prioridad {}

Vulnerabilidades y problemas bloqueantes o criticos:

- [BUG / CRITICAL] java:S5845 src/test/java/cl/duoc/gamer/eventos/service/ArchivoValidadoTest.java:23: Change the assertion arguments to not compare dissimilar types.

