/**
 * Camada de interfaces: comunicação externa com a aplicação.
 *
 * <p>Contém os adaptadores de entrada, inicialmente REST: controllers,
 * requests e responses. Um controller valida a requisição, converte o request
 * em uma chamada a um port de entrada de {@code application} e converte o
 * resultado em um response.
 *
 * <p>Regras de dependência:
 * <ul>
 *   <li>Pode depender de {@code application} e de frameworks web.</li>
 *   <li>Não contém regras de negócio.</li>
 *   <li>Não acessa repositórios nem outras classes de {@code infrastructure}.</li>
 * </ul>
 *
 * <p>Os controllers são testados separadamente, com os ports de entrada
 * simulados.
 *
 * <p>Verificado por {@code ArchitectureTest}.
 */
package com.fleetpulse.identity.interfaces;
