/**
 * Camada de domínio: conceitos e regras centrais do negócio de identidade.
 *
 * <p>Contém entidades, value objects, enums e exceções de domínio, com os
 * comportamentos que protegem suas regras.
 *
 * <p>Regras de dependência:
 * <ul>
 *   <li>Depende apenas do Java. Não usa Spring, JPA, Hibernate nem bibliotecas
 *       de banco ou HTTP.</li>
 *   <li>Não conhece {@code application}, {@code infrastructure} nem
 *       {@code interfaces}.</li>
 * </ul>
 *
 * <p>Por isso pode ser testada com JUnit puro, sem inicializar o Spring.
 *
 * <p>Verificado por {@code ArchitectureTest}.
 */
package com.fleetpulse.identity.domain;
