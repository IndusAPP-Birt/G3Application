package eus.birtlh.g3.machine;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class MachineTest {

    private static final LocalDate FECHA_SERVICIO = LocalDate.of(2020, 1, 1);

    @Test
    @DisplayName("El alta inicializa la máquina como activa y conserva los datos recibidos")
    void crearMaquina_iniciaElEstadoActivoYConservaLosDatos() {
        Machine maquina = crearBomba();

        assertThat(maquina.getAssetCode()).isEqualTo("MAQ-BOMBA-01");
        assertThat(maquina.getName()).isEqualTo("Bomba");
        assertThat(maquina.getManufacturer()).isEqualTo("Fagor");
        assertThat(maquina.getModel()).isEqualTo("B-01");
        assertThat(maquina.getSerialNumber()).isEqualTo("SN-BOMBA-01");
        assertThat(maquina.getLocation()).isEqualTo("Nave 1");
        assertThat(maquina.getCommissionedAt()).isEqualTo(FECHA_SERVICIO);
        assertThat(maquina.getStatus()).isEqualTo(MachineStatus.ACTIVE);
    }

    @Test
    @DisplayName("El alta admite los campos opcionales sin valor")
    void crearMaquina_admiteLosCamposOpcionalesNulos() {
        Machine maquina = new Machine("MAQ-BOMBA-01", "Bomba", null, null, null, null, FECHA_SERVICIO);

        assertThat(maquina.getManufacturer()).isNull();
        assertThat(maquina.getModel()).isNull();
        assertThat(maquina.getSerialNumber()).isNull();
        assertThat(maquina.getLocation()).isNull();
    }

    @Test
    @DisplayName("La edición cambia los datos editables y conserva el código patrimonial y la fecha de puesta en servicio")
    void cambiarDatos_actualizaLosCamposEditablesYConservaElCodigoYLaFechaDePuestaEnServicio() {
        Machine maquina = crearBomba();

        maquina.changeName("Bomba auxiliar");
        maquina.changeManufacturer("Fabricante nuevo");
        maquina.changeModel("B-02");
        maquina.changeSerialNumber("SN-BOMBA-02");
        maquina.changeLocation("Nave 2");
        maquina.changeStatus(MachineStatus.INACTIVE);

        assertThat(maquina.getName()).isEqualTo("Bomba auxiliar");
        assertThat(maquina.getManufacturer()).isEqualTo("Fabricante nuevo");
        assertThat(maquina.getModel()).isEqualTo("B-02");
        assertThat(maquina.getSerialNumber()).isEqualTo("SN-BOMBA-02");
        assertThat(maquina.getLocation()).isEqualTo("Nave 2");
        assertThat(maquina.getStatus()).isEqualTo(MachineStatus.INACTIVE);
        assertThat(maquina.getAssetCode()).isEqualTo("MAQ-BOMBA-01");
        assertThat(maquina.getCommissionedAt()).isEqualTo(FECHA_SERVICIO);
    }

    @Test
    @DisplayName("La corrección cambia únicamente el código patrimonial")
    void corregirCodigoPatrimonial_conservaLosDemasDatosDeLaMaquina() {
        Machine original = crearBomba();
        Machine corregida = crearBomba();
        original.changeStatus(MachineStatus.RETIRED);
        corregida.changeStatus(MachineStatus.RETIRED);

        corregida.changeAssetCode("MAQ-BOMBA-02");

        assertThat(corregida.getAssetCode()).isEqualTo("MAQ-BOMBA-02");
        assertThat(corregida).usingRecursiveComparison().ignoringFields("assetCode").isEqualTo(original);
    }

    private static Machine crearBomba() {
        return new Machine("MAQ-BOMBA-01", "Bomba", "Fagor", "B-01", "SN-BOMBA-01", "Nave 1", FECHA_SERVICIO);
    }
}
