package eus.birtlh.g3.machine.repository;

import eus.birtlh.g3.machine.Machine;
import eus.birtlh.g3.machine.MachineStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio de máquinas.
 */
public interface MachineRepository extends JpaRepository<Machine, Long> {

    /**
     * Busca máquinas cuyo código patrimonial contiene el texto indicado, sin distinguir entre
     * mayúsculas y minúsculas.
     *
     * @param assetCode texto de búsqueda del código patrimonial
     * @param pageable  configuración de página, tamaño y orden solicitados
     * @return página de máquinas coincidentes, que puede estar vacía
     */
    Page<Machine> findByAssetCodeContainingIgnoreCase(String assetCode, Pageable pageable);

    /**
     * Busca máquinas cuyo número de serie contiene el texto indicado, sin distinguir entre
     * mayúsculas y minúsculas.
     *
     * @param serialNumber texto de búsqueda del número de serie
     * @param pageable     configuración de página, tamaño y orden solicitados
     * @return página de máquinas coincidentes, que puede estar vacía
     */
    Page<Machine> findBySerialNumberContainingIgnoreCase(String serialNumber, Pageable pageable);

    /**
     * Busca máquinas según su estado operativo.
     *
     * @param status   estado operativo con el que filtrar
     * @param pageable configuración de página, tamaño y orden solicitados
     * @return página de máquinas con el estado indicado, que puede estar vacía
     */
    Page<Machine> findByStatus(MachineStatus status, Pageable pageable);

    /**
     * Comprueba si ya existe una máquina con el código patrimonial indicado.
     *
     * @param assetCode código patrimonial normalizado que se desea comprobar
     * @return {@code true} si el código está asignado a una máquina o {@code false} en caso contrario
     */
    boolean existsByAssetCode(String assetCode);

    /**
     * Comprueba si el código patrimonial ya está asignado a una máquina distinta de la indicada.
     *
     * @param assetCode código patrimonial normalizado que se desea comprobar
     * @param id        ID de la máquina que se excluye de la comprobación
     * @return {@code true} si el código pertenece a otra máquina o {@code false} en caso contrario
     */
    boolean existsByAssetCodeAndIdNot(String assetCode, Long id);

    /**
     * Comprueba si ya existe una máquina con el número de serie indicado.
     *
     * @param serialNumber número de serie que se desea comprobar
     * @return {@code true} si el número de serie está asignado a una máquina o {@code false} en caso contrario
     */
    boolean existsBySerialNumber(String serialNumber);

    /**
     * Comprueba si el número de serie ya está asignado a una máquina distinta de la indicada.
     *
     * @param serialNumber número de serie que se desea comprobar
     * @param id           ID de la máquina que se excluye de la comprobación
     * @return {@code true} si el número de serie pertenece a otra máquina o {@code false} en caso contrario
     */
    boolean existsBySerialNumberAndIdNot(String serialNumber, Long id);
}
