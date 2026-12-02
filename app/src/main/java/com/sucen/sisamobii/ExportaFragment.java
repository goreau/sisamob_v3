package com.sucen.sisamobii;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.net.Uri;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.gson.JsonParseException;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import producao.Alado;
import producao.Coordenadas;
import producao.Edl;
import producao.VcFolha;
import producao.VcImovel;
import producao.VcOvitrampa;
import utilitarios.LoadingDialog;
import utilitarios.MyToast;
import utilitarios.PostService;
import webservice.Utils;

public class ExportaFragment extends Fragment implements PostService.OnServiceCallCompleted {

    // Componentes de UI e Contexto
    private Context context;
    private TextView tvResumo;
    private TextView tvConecta;
    private Spinner spQuadra;
    private Button btnExportar;
    private LoadingDialog load;
    private MyToast toast;
    private List<String> valQuart = new ArrayList<>();

    // Controle da etapa atual da sincronização
    private int etapaAtual = 0;

    // Constantes para identificar cada sincronização
    private static final int ETAPA_VC_FOLHA = 1;
    private static final int ETAPA_VC_IMOVEL = 2;
    private static final int ETAPA_OVITRAMPA = 3;
    private static final int ETAPA_COORDENADAS = 4;
    private static final int ETAPA_ALADO = 5;
    private static final int ETAPA_EDL = 6;
    private static final int ETAPA_CONCLUIDO = 7;

    public interface OnFragmentInteractionListener {
        void onFragmentInteraction(Uri uri);
    }

    private OnFragmentInteractionListener mListener;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        this.context = context;
        if (context instanceof OnFragmentInteractionListener) {
            mListener = (OnFragmentInteractionListener) context;
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        mListener = null;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_envio, container, false);

        // Inicialização de UI e utilitários
        tvResumo = view.findViewById(R.id.tvResEnvio);
        tvConecta = view.findViewById(R.id.tvConecta);
        spQuadra = view.findViewById(R.id.spEnviaQuadra);

        btnExportar = view.findViewById(R.id.btSincroniza);

        toast = new MyToast(requireActivity(), Toast.LENGTH_LONG);
        load = new LoadingDialog(context,"Aguarde. Enviando registros...");

        if (btnExportar != null) {
            btnExportar.setOnClickListener(this::sincro);
        }

        setupComps();

        return view;
    }

    private void setupComps() {
        if (isConnected()) {
            Drawable img = ContextCompat.getDrawable(context, R.drawable.verde);
            tvConecta.setText("Conectado");
            tvConecta.setCompoundDrawablesWithIntrinsicBounds(img, null, null, null);
        } else {
            Drawable img = ContextCompat.getDrawable(context, R.drawable.vermelho);
            tvConecta.setText("Não conectado");
            tvConecta.setCompoundDrawablesWithIntrinsicBounds(img, null, null, null);
        }
        iniciaResumo();
    }

    private boolean isConnected() {
        ConnectivityManager connMgr = (ConnectivityManager) requireContext().getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connMgr == null) return false;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Network network = connMgr.getActiveNetwork();
            if (network == null) return false;

            NetworkCapabilities capabilities = connMgr.getNetworkCapabilities(network);
            return capabilities != null && (
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
            );
        } else {
            return checarConexaoLegada(connMgr);
        }
    }

    // Método auxiliar com anotação isolada para omitir o aviso do NetworkInfo e isConnected()
    @SuppressWarnings("deprecation")
    private boolean checarConexaoLegada(ConnectivityManager connMgr) {
        NetworkInfo networkInfo = connMgr.getActiveNetworkInfo();
        return networkInfo != null && networkInfo.isConnected();
    }

    // --- PONTO DE ENTRADA DO BOTÃO DE SINCRONIZAÇÃO ---
    public void sincro(View v) {
        if (!isConnected()) {
            toast.show("Sem conexão com a internet.");
            return;
        }

        tvResumo.setText("Iniciando sincronização...\n");
        etapaAtual = ETAPA_VC_FOLHA;
        processarProximaEtapa();
    }

    // --- GERENCIADOR DO FLUXO EM CADEIA ---
    private void processarProximaEtapa() {
        switch (etapaAtual) {
            case ETAPA_VC_FOLHA:
                sincVcFolha();
                break;
            case ETAPA_VC_IMOVEL:
                sincVcImovel();
                break;
            case ETAPA_OVITRAMPA:
                sincOvitrampa();
                break;
            case ETAPA_COORDENADAS:
                sincCoordenadas();
                break;
            case ETAPA_ALADO:
                sincAlado();
                break;
            case ETAPA_EDL:
                sincEdl();
                break;
            case ETAPA_CONCLUIDO:
                finalizarSincronizacao();
                break;
        }
    }

    // --- CALLBACK DISPARADO QUANDO A API RESPONDE ---
    @Override
    public void onServiceCallComplete(String retorno) {
        if (!isAdded()) return;

        if (retorno != null) {
            tvResumo.append("\n" + retorno);
        }

        // Avança para a próxima etapa e dispara o próximo envio
        etapaAtual++;
        processarProximaEtapa();
    }

    // --- MÉTODOS DE SINCRONIZAÇÃO INDIVIDUAIS ---

    public void sincVcFolha() {
        final VcFolha controller = new VcFolha(0);
        controller.getAllImoveis();
        if (controller.dbSyncCount() != 0) {
            if (load != null && !load.isShowing()) load.show();

            String qt = (valQuart != null && !valQuart.isEmpty() && spQuadra != null)
                    ? valQuart.get(spQuadra.getSelectedItemPosition()) : "0";
            String dados = controller.composeJSONfromSQLite(qt);

            enviarDadosPost("vc_folha", dados, ETAPA_VC_FOLHA, this);
        } else {
          //  tvResumo.append("\n -Visita a imóveis (Folha): 0 registros.");
            etapaAtual++;
            processarProximaEtapa();
        }
    }

    private void iniciaResumo() {
        final VcFolha controllerF = new VcFolha(0);
        int qt = controllerF.dbSyncCount();
        if (qt > 0) {
            tvResumo.append("\n .Visita a Imóveis: "+qt+" registros.");
            List<String> list = controllerF.combo();
            valQuart = controllerF.id_Quart;
            ArrayAdapter<String> dados = new ArrayAdapter<String>(getActivity(), android.R.layout.simple_spinner_item,list);

            dados.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spQuadra.setAdapter(dados);
        }
        final VcImovel controllerI = new VcImovel(0);
        qt = controllerI.dbSyncCount();
        if (qt > 0) {
            tvResumo.append("\n .Imóveis Cadastrados: "+qt+" registros.");
        }
        final VcOvitrampa controllerO = new VcOvitrampa(0);
        qt = controllerO.dbSyncCount();
        if (qt > 0) {
            tvResumo.append("\n .Ovitrampa: "+qt+" registros.");
        }
        final Coordenadas controllerC = new Coordenadas(0);
        qt = controllerC.dbSyncCount();
        if (qt > 0) {
            tvResumo.append("\n .Coordenadas: "+qt+" registros.");
        }
        final Alado controllerA = new Alado(0);
        qt = controllerA.dbSyncCount();
        if (qt > 0) {
            tvResumo.append("\n .Captura de Alados: "+qt+" registros.");
        }
    }

    private void sincVcImovel() {
        final VcImovel controller = new VcImovel(0);
        controller.getAllImoveis();
        if (controller.dbSyncCount() != 0) {
            if (load != null && !load.isShowing()) load.show();
            String dados = controller.composeJSONfromSQLite();

            enviarDadosPost("vc_imovel", dados, ETAPA_VC_IMOVEL, this);
        } else {
          //  tvResumo.append("\n -Imóveis cadastrados: 0 registros.");
            etapaAtual++;
            processarProximaEtapa();
        }
    }

    public void sincOvitrampa() {
        final VcOvitrampa controller = new VcOvitrampa(0);
        controller.getAllImoveis();
        if (controller.dbSyncCount() != 0) {
            if (load != null && !load.isShowing()) load.show();
            String dados = controller.composeJSONfromSQLite();

            enviarDadosPost("vc_ovitrampa", dados, ETAPA_OVITRAMPA, this);
        } else {
          //  tvResumo.append("\n -Ovitrampa: 0 registros.");
            etapaAtual++;
            processarProximaEtapa();
        }
    }

    public void sincCoordenadas() {
        final Coordenadas controller = new Coordenadas(0);
        if (controller.dbSyncCount() != 0) {
            if (load != null && !load.isShowing()) load.show();
            String dados = controller.composeJSONfromSQLite();

            enviarDadosPost("coordenadas", dados, ETAPA_COORDENADAS, this);
        } else {
         //   tvResumo.append("\n -Coordenadas: 0 registros.");
            etapaAtual++;
            processarProximaEtapa();
        }
    }

    private void sincAlado() {
        final Alado controller = new Alado(0);
        controller.getAllImoveis();
        if (controller.dbSyncCount() != 0) {
            if (load != null && !load.isShowing()) load.show();
            String dados = controller.composeJSONfromSQLite();

            enviarDadosPost("alado", dados, ETAPA_ALADO, this);
        } else {
           // tvResumo.append("\n -Captura Alados: 0 registros.");
            etapaAtual++;
            processarProximaEtapa();
        }
    }

    private void sincEdl() {
        final Edl controller = new Edl(0);
        controller.getAllEdls();
        if (controller.dbSyncCount() != 0) {
            if (load != null && !load.isShowing()) load.show();
            String dados = controller.composeJSONfromSQLite();

            enviarDadosPost("edl", dados, ETAPA_EDL, this);
        } else {
          //  tvResumo.append("\n -EDL: 0 registros.");
            etapaAtual++;
            processarProximaEtapa();
        }
    }

    private void finalizarSincronizacao() {
        if (load != null && load.isShowing()) {
            load.dismiss();
        }
        toast.show("Sincronização concluída com sucesso!");
        tvResumo.append("\n\n--- Processo Finalizado ---");
    }

    public void enviarDadosPost(final String tipo, final String dados, final int tab, final PostService.OnServiceCallCompleted listener) {
        final String url = "https://sisapi.saude.sp.gov.br/api/recebe/dados"; //"http://200.144.1.23/sisapi/api/recebe/dados";//
        RequestQueue queue = Volley.newRequestQueue(requireContext());

        // 1. Cria o corpo JSON
        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("tipo", tipo);
            jsonBody.put("dados", new JSONArray(dados));
        } catch (JSONException e) {
            e.printStackTrace();
            toast.show("Erro ao formatar os dados para envio.");
            if (load != null && load.isShowing()) {
                load.dismiss();
            }
            return;
        }

        // 2. Cria a requisição Volley
        JsonObjectRequest jsonRequest = new JsonObjectRequest(
                Request.Method.POST,
                url,
                jsonBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            JSONArray arrayRetorno = response.getJSONArray("retorno");

                            Utils util = new Utils(context);
                            String retorno = util.parseRetorno(arrayRetorno.toString(), tab);

                            if (listener != null) {
                                listener.onServiceCallComplete(retorno);
                            }
                        } catch (JSONException | JsonParseException e) {
                            Log.e(tipo, e.getMessage() != null ? e.getMessage() : "Erro de Parse");
                            tvResumo.append("\nErro ao ler resposta: " + e.getMessage());
                            if (load != null && load.isShowing()) {
                                load.dismiss();
                            }
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        String mensagemErro = "Erro desconhecido";

                        if (error instanceof TimeoutError) {
                            mensagemErro = "O tempo de conexão expirou.";
                        } else if (error instanceof NoConnectionError) {
                            mensagemErro = "Sem conexão com a internet.";
                        } else if (error.networkResponse != null && error.networkResponse.data != null) {
                            int statusCode = error.networkResponse.statusCode;
                            String body = new String(error.networkResponse.data);
                            mensagemErro = "Status: " + statusCode + " - " + body;
                        } else if (error.getMessage() != null) {
                            mensagemErro = error.getMessage();
                        }

                        tvResumo.append("\nErro no envio de " + tipo + ": " + mensagemErro);
                        toast.show("Falha no envio da tabela: " + tipo);

                        if (load != null && load.isShowing()) {
                            load.dismiss();
                        }

                        Log.e("VOLLEY_ERROR", mensagemErro);
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                headers.put("Authorization", "Bearer \"07WesTIoBfxZTUQ7G9BVcRlX4cuVba5+JjVoW4szUUg=\"");
                return headers;
            }
        };

        // 3. Adiciona na fila do Volley
        queue.add(jsonRequest);
    }
}