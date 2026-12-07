package com.fincomun.identificacion.component;

import java.util.List;
import java.sql.ResultSet;
import java.sql.Connection;
import java.util.ArrayList;
import oracle.jdbc.OracleTypes;
import lombok.extern.slf4j.Slf4j;
import java.sql.CallableStatement;
import org.springframework.stereotype.Component;
import com.fincomun.identificacion.model.RespuestaValidarIneModel;
import com.fincomun.identificacion.utilities.ConexionFimpeINEUtilities;
import com.fincomun.identificacion.utilities.PropiedadesFimpeINEUtilities;
import java.io.StringReader;

@Slf4j
@Component
public class ProcedFimpeINEComponent extends ConexionFimpeINEUtilities {

    private Connection abrir_conexion() {

        try {

            return this.conexion();

        } catch (Exception e) {

            return null;

        }

    }

    private Integer cerrar_conexion(CallableStatement declaracion, Connection conexion) {

        try {

            conexion.close();
            declaracion.close();

            return 0;

        } catch (Exception e) {

            log.error("EXEPCION AL CERRAR LA CONEXION DE BASE DE DATOS");
            log.error("");
            log.error(e.getMessage());
            log.error("");
            log.error("");

            return 1;

        }

    }

    public Integer registrar_datos_ine(String cic, String id_ciudadano, RespuestaValidarIneModel respuesta_servicio, String transaccion, String curp) {

        CallableStatement declaracion = null;

        Connection conexion = abrir_conexion();

        if (conexion != null) {

            String consulta = "BEGIN " + PropiedadesFimpeINEUtilities.PAQUETE_PROCEDIMIENTOS + "."
                    + PropiedadesFimpeINEUtilities.PROCEDIMIENTO_REGISTRAR_DATOS_INE
                    + "(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?); END;";

            try {

                declaracion = conexion.prepareCall(consulta);

                declaracion.setString(1, transaccion);
                declaracion.setString(2, cic);
                declaracion.setString(3, id_ciudadano);
                declaracion.setString(4, respuesta_servicio.getReferencia());
                declaracion.setString(5, PropiedadesFimpeINEUtilities.VALOR_INSTITUCION_SERVICIO_VALIDACION_INE);
                declaracion.setString(6, respuesta_servicio.getFecha());
                declaracion.setString(7, respuesta_servicio.getEstatus());
                declaracion.setString(8, respuesta_servicio.getMensaje());
                declaracion.setString(9, respuesta_servicio.getCodigoValidacion());
                declaracion.setString(10, respuesta_servicio.getClaveMensaje());
                declaracion.setString(11, respuesta_servicio.getClaveElector());
                declaracion.setString(12, respuesta_servicio.getNumeroEmision());
                declaracion.setString(13, respuesta_servicio.getAnioRegistro());
                declaracion.setString(14, respuesta_servicio.getAnioEmision());
                declaracion.setString(15, respuesta_servicio.getVigencia());
                declaracion.setString(16, respuesta_servicio.getOcr());
                declaracion.setString(17, respuesta_servicio.getCic());
                declaracion.setString(18, respuesta_servicio.getDistritoFederal());
                declaracion.setString(19, respuesta_servicio.getInformacionAdicional());
                declaracion.setString(20, curp);

                declaracion.registerOutParameter(21, OracleTypes.NUMBER);
                declaracion.execute();

                Integer resultado = declaracion.getInt(21);
                cerrar_conexion(declaracion, conexion);

                return resultado;

            } catch (Exception e) {

                cerrar_conexion(declaracion, conexion);

                log.error("ERROR AL REGISTRAR DATOS INE");
                log.error("");
                log.error(e.getMessage());
                log.error("");
                log.error("");

                return 2;

            }

        }

        return 2;

    }

    public List<Integer> obtener_configuracion(Integer identificador, String institucion, Integer estatus) {

        CallableStatement declaracion = null;
        Connection conexion = abrir_conexion();

        List<Integer> parametros = new ArrayList<>();

        if (conexion != null) {

            String consulta = "BEGIN " + PropiedadesFimpeINEUtilities.PAQUETE_PROCEDIMIENTOS + "." + PropiedadesFimpeINEUtilities.PROCEDIMIENTO_OBTENERCONFIGURACION + "(?, ?, ?, ?); END;";

            try {

                declaracion = conexion.prepareCall(consulta);

                declaracion.setInt(1, identificador);
                declaracion.setString(2, institucion);
                declaracion.setInt(3, estatus);
                declaracion.registerOutParameter(4, OracleTypes.CURSOR);

                declaracion.execute();

                parametros.add(0);
                ResultSet registros = (ResultSet) declaracion.getObject(4);

                while (registros.next()) {

                    parametros.add(registros.getInt("PETICIONES_PERMITIDAS_NUM"));
                    parametros.add(registros.getInt("PETICIONES_REALIZADAS_E_NUM"));
                    parametros.add(registros.getInt("PETICIONES_REALIZADAS_F_NUM"));

                }

                Integer finalizar = cerrar_conexion(declaracion, conexion);

                if (finalizar == 0) {

                    return parametros;

                } else {

                    parametros.add(3);

                    return parametros;

                }

            } catch (Exception e) {

                cerrar_conexion(declaracion, conexion);

                log.error("EXCEPCION AL CONSULTAR EL NUMERO DE PETICIONES");
                log.error("");
                log.error(e.getMessage());
                log.error("");
                log.error("");

                parametros.add(2);

                return parametros;

            }

        } else {

            parametros.add(1);

            return parametros;

        }

    }

    public Integer registrar_bitacora(String solicitud, String respuesta, Integer estado) {

        CallableStatement declaracion = null;
        Connection conexion = abrir_conexion();

        if (conexion != null) {

            String consulta = "BEGIN " + PropiedadesFimpeINEUtilities.PAQUETE_PROCEDIMIENTOS + "." + PropiedadesFimpeINEUtilities.PROCEDIMIENTO_REGISTRARBITACORA + "(?, ?, ?, ?, ?); END;";

            try {

                declaracion = conexion.prepareCall(consulta);

                declaracion.setString(1, solicitud);
                declaracion.setString(2, respuesta);
                declaracion.setInt(3, estado);
                declaracion.registerOutParameter(4, OracleTypes.NUMBER);
                declaracion.registerOutParameter(5, OracleTypes.NUMBER);

                declaracion.execute();

                Integer resultado = declaracion.getInt(5);

                cerrar_conexion(declaracion, conexion);

                return resultado;

            } catch (Exception e) {

                cerrar_conexion(declaracion, conexion);

                log.error("EXCEPCION AL REGISTRAR EN BITACORA");
                log.error("");
                log.error(e.getMessage());
                log.error("");
                log.error("");

                return null;

            }

        } else {

            return null;

        }

    }

    public Integer portal_valido(Integer identificador, String nombre) {

        CallableStatement declaracion = null;
        Connection conexion = abrir_conexion();

        if (conexion != null) {

            String consulta = "BEGIN " + PropiedadesFimpeINEUtilities.PAQUETE_PROCEDIMIENTOS + "." + PropiedadesFimpeINEUtilities.PROCEDIMIENTO_VALIDARPORTAL + "(?, ?, ?); END;";

            try {

                declaracion = conexion.prepareCall(consulta);

                declaracion.setInt(1, identificador);
                declaracion.setString(2, nombre);
                declaracion.registerOutParameter(3, OracleTypes.NUMBER);

                declaracion.execute();

                Integer resultado = declaracion.getInt(3);

                Integer finalizar = cerrar_conexion(declaracion, conexion);

                if (finalizar == 0) {

                    return resultado;

                } else {

                    return 5;

                }

            } catch (Exception e) {

                cerrar_conexion(declaracion, conexion);

                log.error("EXCEPCION AL VALIDAR PORTAL");
                log.error("");
                log.error(e.getMessage());
                log.error("");
                log.error("");

                return 4;

            }

        } else {

            return 3;

        }

    }

    public Integer registrar_solicitud(String nombre_portal, Integer identificador_portal, String cnombre, String apaterno,
            String amaterno, String reconocimiento, String aregistro, String aemision, String cclave, String nemision, String celector, String cidentificador,
            Integer bidentificador, String rostro_base64) {

        CallableStatement declaracion = null;
        Connection conexion = abrir_conexion();

        if (conexion != null) {

            String consulta = "BEGIN " + PropiedadesFimpeINEUtilities.PAQUETE_PROCEDIMIENTOS + "." + PropiedadesFimpeINEUtilities.PROCEDIMIENTO_REGISTRARSOLICITUD + "(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?); END;";

            try {

                declaracion = conexion.prepareCall(consulta);

                declaracion.setString(1, nombre_portal);
                declaracion.setInt(2, identificador_portal);
                declaracion.setString(3, cnombre);
                declaracion.setString(4, apaterno);
                declaracion.setString(5, amaterno);
                declaracion.setString(6, reconocimiento);
                declaracion.setString(7, aregistro);
                declaracion.setString(8, aemision);
                declaracion.setString(9, cclave);
                declaracion.setString(10, nemision);
                declaracion.setString(11, celector);
                declaracion.setString(12, cidentificador);
                declaracion.setInt(13, bidentificador);

                if (rostro_base64 != null) {

                    declaracion.setClob(
                            14,
                            new StringReader(rostro_base64)
                    );

                } else {

                    declaracion.setNull(14, OracleTypes.CLOB);

                }

                declaracion.registerOutParameter(15, OracleTypes.NUMBER);
                declaracion.registerOutParameter(16, OracleTypes.NUMBER);

                declaracion.execute();

                Integer resultado = declaracion.getInt(16);

                cerrar_conexion(declaracion, conexion);

                return resultado;

            } catch (Exception e) {

                cerrar_conexion(declaracion, conexion);

                log.error("EXCEPCION AL REGISTRAR SOLICITUD");
                log.error("");
                log.error(e.getMessage());
                log.error("");
                log.error("");

                return null;

            }

        } else {

            return null;

        }

    }

    public Integer registrar_servicio(String codigo, String descripcion, String respuesta, String solicitud, String resultados, Integer solicitud_identificador, String referencia) {

        CallableStatement declaracion = null;
        Connection conexion = abrir_conexion();

        if (conexion != null) {

            String consulta = "BEGIN " + PropiedadesFimpeINEUtilities.PAQUETE_PROCEDIMIENTOS + "." + PropiedadesFimpeINEUtilities.PROCEDIMIENTO_REGISTRARSERVICIO + "(?, ?, ?, ?, ?, ?, ?, ?); END;";

            try {

                declaracion = conexion.prepareCall(consulta);

                declaracion.setString(1, codigo);
                declaracion.setString(2, descripcion);
                declaracion.setString(3, respuesta);
                declaracion.setString(4, solicitud);
                declaracion.setString(5, resultados);
                declaracion.setInt(6, solicitud_identificador);
                declaracion.setString(7, referencia);
                declaracion.registerOutParameter(8, OracleTypes.NUMBER);

                declaracion.execute();

                Integer resultado = declaracion.getInt(8);

                cerrar_conexion(declaracion, conexion);

                return resultado;

            } catch (Exception e) {

                cerrar_conexion(declaracion, conexion);

                log.error("EXCEPCION AL REGISTRAR SERVICIO");
                log.error("");
                log.error(e.getMessage());
                log.error("");
                log.error("");

                return null;

            }

        } else {

            return null;

        }

    }

    public Integer actualizar_peticiones(Integer proceso, Integer identificador) {

        CallableStatement declaracion = null;
        Connection conexion = abrir_conexion();

        if (conexion != null) {

            String consulta = "BEGIN " + PropiedadesFimpeINEUtilities.PAQUETE_PROCEDIMIENTOS + "." + PropiedadesFimpeINEUtilities.PROCEDIMIENTO_ACTUALIZARPETICIONES + "(?, ?, ?); END;";

            try {

                declaracion = conexion.prepareCall(consulta);

                declaracion.setInt(1, proceso);
                declaracion.setInt(2, identificador);
                declaracion.registerOutParameter(3, OracleTypes.NUMBER);

                declaracion.execute();

                Integer resultado = declaracion.getInt(3);

                Integer finalizar = cerrar_conexion(declaracion, conexion);

                if (finalizar == 0) {

                    return resultado;

                } else {

                    return 4;

                }

            } catch (Exception e) {

                cerrar_conexion(declaracion, conexion);

                log.error("EXCEPCION AL ACTUALIZAR PETICIONES");
                log.error("");
                log.error(e.getMessage());
                log.error("");
                log.error("");

                return 3;

            }

        } else {

            return 2;

        }

    }

    public String obtener_parametro(String clave) {

        String parametro = "";
        CallableStatement declaracion = null;
        Connection conexion = abrir_conexion();

        if (conexion != null) {

            String consulta = "BEGIN " + PropiedadesFimpeINEUtilities.PAQUETE_PROCEDIMIENTOS + "." + PropiedadesFimpeINEUtilities.PROCEDIMIENTO_OBTENER_PARAMETRO + "(?, ?); END;";

            try {

                declaracion = conexion.prepareCall(consulta);

                declaracion.setString(1, clave);
                declaracion.registerOutParameter(2, OracleTypes.CURSOR);

                declaracion.execute();
                ResultSet registros = (ResultSet) declaracion.getObject(2);

                while (registros.next()) {

                    parametro = registros.getString("VALOR_VAR");

                }

                Integer finalizar = cerrar_conexion(declaracion, conexion);

                if (finalizar == 0) {

                    return parametro;

                } else {

                    return parametro;

                }

            } catch (Exception e) {

                cerrar_conexion(declaracion, conexion);

                log.error("EXCEPCION AL OBTENER PARAMETRO");
                log.error("");
                log.error(e.getMessage());
                log.error("");
                log.error("");

                return parametro;

            }

        } else {

            return parametro;

        }

    }

    public List<Integer> consultar_bloqueo_ine(String imei_id) {

        List<Integer> parametros = new ArrayList<>();

        String consulta = "BEGIN "
                + PropiedadesFimpeINEUtilities.PAQUETE_PROCEDIMIENTOS + "."
                + PropiedadesFimpeINEUtilities.PROCEDIMIENTO_CONSULTAR_BLOQUEO_INE
                + "(?, ?, ?, ?, ?); END;";

        try (Connection conexion = abrir_conexion()) {

            if (conexion == null) {
                throw new IllegalStateException(
                        "No fue posible obtener la conexion");
            }

            try (CallableStatement declaracion = conexion.prepareCall(consulta)) {

                declaracion.setString(1, imei_id);

                declaracion.registerOutParameter(2, OracleTypes.NUMBER);
                declaracion.registerOutParameter(3, OracleTypes.NUMBER);
                declaracion.registerOutParameter(4, OracleTypes.NUMBER);
                declaracion.registerOutParameter(5, OracleTypes.NUMBER);

                declaracion.execute();

                parametros.add(declaracion.getInt(5));
                parametros.add(declaracion.getInt(2));
                parametros.add(declaracion.getInt(3));
                parametros.add(declaracion.getInt(4));

                return parametros;
            }

        } catch (Exception e) {

            log.error("ERROR AL CONSULTAR BLOQUEO INE", e);

            throw new IllegalStateException(
                    "Error al consultar bloqueo INE", e);
        }
    }

    public List<Integer> registrar_intento_ine(String imei_id) {

        List<Integer> parametros = new ArrayList<>();

        String consulta = "BEGIN "
                + PropiedadesFimpeINEUtilities.PAQUETE_PROCEDIMIENTOS + "."
                + PropiedadesFimpeINEUtilities.PROCEDIMIENTO_REGISTRAR_INTENTO_INE
                + "(?, ?, ?, ?, ?, ?); END;";

        try (Connection conexion = abrir_conexion()) {

            if (conexion == null) {
                throw new IllegalStateException(
                        "No fue posible obtener la conexion");
            }

            try (CallableStatement declaracion = conexion.prepareCall(consulta)) {

                declaracion.setString(1, imei_id);

                declaracion.setInt(2, Integer.parseInt(
                        PropiedadesFimpeINEUtilities.INE_V4_MAX_INTENTOS));

                declaracion.setInt(3, Integer.parseInt(
                        PropiedadesFimpeINEUtilities.INE_V4_MINUTOS_BLOQUEO));

                declaracion.registerOutParameter(4, OracleTypes.NUMBER);
                declaracion.registerOutParameter(5, OracleTypes.NUMBER);
                declaracion.registerOutParameter(6, OracleTypes.NUMBER);

                declaracion.execute();

                parametros.add(declaracion.getInt(6));
                parametros.add(declaracion.getInt(5));
                parametros.add(declaracion.getInt(4));

                return parametros;
            }

        } catch (Exception e) {

            log.error("ERROR AL REGISTRAR INTENTO INE", e);

            throw new IllegalStateException(
                    "Error al registrar intento INE", e);
        }
    }

    public Integer eliminar_intentos_ine(String imei_id) {

        String consulta = "BEGIN "
                + PropiedadesFimpeINEUtilities.PAQUETE_PROCEDIMIENTOS + "."
                + PropiedadesFimpeINEUtilities.PROCEDIMIENTO_ELIMINAR_INTENTOS_INE
                + "(?, ?); END;";

        try (Connection conexion = abrir_conexion()) {

            if (conexion == null) {
                throw new IllegalStateException(
                        "No fue posible obtener la conexion");
            }

            try (CallableStatement declaracion = conexion.prepareCall(consulta)) {

                declaracion.setString(1, imei_id);

                declaracion.registerOutParameter(2, OracleTypes.NUMBER);

                declaracion.execute();

                return declaracion.getInt(2);
            }

        } catch (Exception e) {

            log.error("ERROR AL ELIMINAR INTENTOS INE", e);

            throw new IllegalStateException(
                    "Error al eliminar intentos INE", e);
        }
    }

}
