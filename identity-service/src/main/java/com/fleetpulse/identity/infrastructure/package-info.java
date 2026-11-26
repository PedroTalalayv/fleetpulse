/**
 * Camada de infraestrutura: implementações técnicas.
 *
 * <p>Contém:
 * <ul>
 *   <li>Persistência: entidades JPA, repositórios Spring Data e os adaptadores
 *       que implementam os ports de saída de {@code application}.</li>
 *   <li>Segurança, quando for desenvolvida.</li>
 *   <li>Configuração: classes {@code @Configuration} que registram os use cases
 *       como beans e ligam cada port à sua implementação.</li>
 * </ul>
 *
 * <p>Regras de dependência:
 * <ul>
 *   <li>Pode depender de {@code application}, {@code domain} e de frameworks.</li>
 *   <li>Não conhece {@code interfaces}.</li>
 * </ul>
 *
 * <p>Seus testes usam os recursos reais (por exemplo, o PostgreSQL).
 *
 * <p>Verificado por {@code ArchitectureTest}.
 */
package com.fleetpulse.identity.infrastructure;
