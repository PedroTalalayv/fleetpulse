/**
 * Camada de aplicação: casos de uso do serviço de identidade.
 *
 * <p>Contém:
 * <ul>
 *   <li>Ports de entrada: interfaces com as operações que a aplicação oferece,
 *       chamadas pelos adaptadores de {@code interfaces}.</li>
 *   <li>Use cases: implementações dos ports de entrada, que orquestram o
 *       domínio.</li>
 *   <li>Ports de saída: interfaces com o que a aplicação precisa do mundo
 *       externo (persistência, hashing, tokens), implementadas em
 *       {@code infrastructure}.</li>
 *   <li>DTOs de entrada e saída dos casos de uso, quando necessários.</li>
 * </ul>
 *
 * <p>Regras de dependência:
 * <ul>
 *   <li>Depende apenas de {@code domain} e do Java.</li>
 *   <li>Não usa Spring, JPA nem Hibernate. Os use cases são registrados como
 *       beans por uma classe {@code @Configuration} em {@code infrastructure}.</li>
 *   <li>Não conhece {@code infrastructure} nem {@code interfaces}.</li>
 * </ul>
 *
 * <p>Por isso os use cases podem ser testados isoladamente, com implementações
 * de teste dos ports de saída.
 *
 * <p>Verificado por {@code ArchitectureTest}.
 */
package com.fleetpulse.identity.application;
