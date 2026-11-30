package br.com.bootloader.application.inventory;

import br.com.bootloader.domain.inventory.InventoryProduct;

import java.sql.SQLException;
import java.util.List;

/**
 * Contrato de persistência para produtos e movimentações de estoque.
 */
public interface InventoryRepository {

    /**
     * Insere um produto pertencente ao usuário.
     *
     * @param product produto a ser salvo
     * @param userId identificador do proprietário
     * @throws SQLException quando o cadastro não puder ser concluído
     */
    void insert(InventoryProduct product, long userId) throws SQLException;

    /**
     * Atualiza um produto pertencente ao usuário.
     *
     * @param product produto atualizado
     * @param userId identificador do proprietário
     * @throws SQLException quando o produto não existir ou não pertencer ao usuário
     */
    void update(InventoryProduct product, long userId) throws SQLException;

    /**
     * Ajusta a quantidade de um produto.
     *
     * @param productId identificador do produto
     * @param userId identificador do proprietário
     * @param change quantidade positiva ou negativa
     * @return {@code true} quando a movimentação foi registrada
     * @throws SQLException quando a operação não puder ser concluída
     */
    boolean adjustQuantity(long productId, long userId, int change) throws SQLException;

    /**
     * Exclui um produto pertencente ao usuário.
     *
     * @param productId identificador do produto
     * @param userId identificador do proprietário
     * @throws SQLException quando o produto não existir ou não pertencer ao usuário
     */
    void delete(long productId, long userId) throws SQLException;

    /**
     * Lista os produtos pertencentes ao usuário.
     *
     * @param userId identificador do proprietário
     * @return produtos ordenados pelo nome
     * @throws SQLException quando a consulta não puder ser executada
     */
    List<InventoryProduct> findAll(long userId) throws SQLException;
}
