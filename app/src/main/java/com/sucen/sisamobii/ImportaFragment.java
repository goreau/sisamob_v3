package com.sucen.sisamobii;

import android.app.AlertDialog;
//import android.app.Fragment;
//import android.app.FragmentManager;
//import android.app.FragmentTransaction;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LightingColorFilter;
import android.graphics.drawable.Drawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import utilitarios.LoadingDialog;
import utilitarios.MyToast;
import webservice.Utils;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.os.Handler;
import android.os.Looper;

import androidx.core.content.ContextCompat;

import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;

public class ImportaFragment extends Fragment{
    RadioGroup rgTipo, rgNivel;
    RadioButton rbSistema, rbCadastro;
    AutoCompleteTextView etLocal;
    Button btImporta;
    TextView tvConecta;
    Switch swLimpa;
    EditText etNome, etQuant;
    LinearLayout glOpcional;
    LinearLayout llLocal;

    int nivel;
    String webUri;
    String baseUrl = "https://sisapi.saude.sp.gov.br/api";
    String resultado = "Recebidos:\n";
    List<String> municipio, id_municipio, colegiado, id_colegiado, drs, id_drs, regional, id_regional;

    boolean limpar = true;

    MyToast toast;

    static Context context;

    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private OnFragmentInteractionListener mListener;

    public ImportaFragment() {
        // Required empty public constructor
    }

    public static ImportaFragment newInstance(String param1, String param2) {
        ImportaFragment fragment = new ImportaFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View v = inflater.inflate(R.layout.activity_importa, container, false);
        setupComps(v);
        return v;
    }

    private void setupComps(View v) {
        this.context = PrincipalActivity.getSisamobContext();
        tvConecta   = (TextView) v.findViewById(R.id.tvConecta);
        rgTipo      = (RadioGroup) v.findViewById(R.id.rgTipo);
        rgNivel     = (RadioGroup) v.findViewById(R.id.rgNivel);
        rbSistema   = (RadioButton) v.findViewById(R.id.rbSistema);
        rbCadastro  = (RadioButton) v.findViewById(R.id.rbCadastro);
        etLocal     = (AutoCompleteTextView) v.findViewById(R.id.etLocal);
        btImporta   = (Button) v.findViewById(R.id.btImporta);
        swLimpa     = (Switch) v.findViewById(R.id.swLimpa);
        etNome      = (EditText) v.findViewById(R.id.etNomeNav);
        etQuant     = (EditText) v.findViewById(R.id.etQuantNav);
        glOpcional  = (LinearLayout) v.findViewById(R.id.opcionalNav);
        llLocal     = (LinearLayout) v.findViewById(R.id.llLocalImp);


        if (isConnected()) {
            // Substituído getResources().getDrawable(...) por ContextCompat.getDrawable(...)
            Drawable img = ContextCompat.getDrawable(this.context, R.drawable.verde);
            tvConecta.setText("Conectado");
            tvConecta.setCompoundDrawablesWithIntrinsicBounds(img, null, null, null);
        } else {
            Drawable img = ContextCompat.getDrawable(this.context, R.drawable.vermelho);
            tvConecta.setText("Não conectado");
            tvConecta.setCompoundDrawablesWithIntrinsicBounds(img, null, null, null);
        }


        swLimpa.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, final boolean isChecked) {
                if (isChecked) {
                    limpar = true;
                } else {
                    //Drawable myIcon = getResources().getDrawable( android.R.drawable.ic_dialog_alert );
                    Drawable myIcon = ContextCompat.getDrawable(context, android.R.drawable.ic_dialog_alert);
                    ColorFilter filter = new LightingColorFilter( Color.RED, Color.RED);
                    myIcon.setColorFilter(filter);
                    new AlertDialog.Builder(getActivity())
                            .setIcon(myIcon)//  android.R.drawable.ic_dialog_alert)
                            .setTitle("Adicionar informação sem excluir as existentes?")
                            .setMessage("Essa opção só deve ser escolhida por usuários que trabalham em mais de um município, caso contrário pode haver duplicação de registros. Deseja manter essa opção?")
                            .setPositiveButton("Sim", new DialogInterface.OnClickListener()
                            {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    limpar = false;
                                }

                            })
                            .setNegativeButton("Não", new DialogInterface.OnClickListener()
                            {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    limpar = true;
                                    swLimpa.setChecked(true);
                                }
                            })
                            .show();
                }
            }
        });

        btImporta.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                chamaProcessa(v);
            }
        });

        rgTipo.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener(){
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.chkCadNav) {
                    glOpcional.setVisibility(View.VISIBLE);
                    llLocal.setVisibility(View.VISIBLE);
                } else if (checkedId ==  R.id.chkSistema) {
                    glOpcional.setVisibility(View.GONE);
                    llLocal.setVisibility(View.GONE);
                } else {
                        glOpcional.setVisibility(View.GONE);
                        llLocal.setVisibility(View.VISIBLE);
                }

            }
        });

        rgNivel.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener(){
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {

             /*   if(checkedId == R.id.chkRegional){
                    addItemsOnLocal(regional);
                } else if(checkedId == R.id.chkDRS){
                    addItemsOnLocal(drs);
                } else*/ if(checkedId == R.id.chkColegiado){
                    addItemsOnLocal(colegiado);
                } else {
                    addItemsOnLocal(municipio);
                }
            }
        });

        criaEntradas();
    }

    // TODO: Rename method, update argument and hook method into UI event
    public void onButtonPressed(Uri uri) {
        if (mListener != null) {
            mListener.onFragmentInteraction(uri);
        }
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof OnFragmentInteractionListener) {
            mListener = (OnFragmentInteractionListener) context;
        } else {
            throw new RuntimeException(context.toString()
                    + " must implement OnFragmentInteractionListener");
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        mListener = null;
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

    private void criaEntradas() {
        XmlPullParserFactory pullParserFactory;
        try {
            pullParserFactory = XmlPullParserFactory.newInstance();
            XmlPullParser parser = pullParserFactory.newPullParser();
            //carrega os xml
            InputStream in_mun = getActivity().getApplicationContext().getAssets().open("municipio.xml");
            InputStream in_idmun = getActivity().getApplicationContext().getAssets().open("id_municipio.xml");
            InputStream in_col = getActivity().getApplicationContext().getAssets().open("colegiado.xml");
            InputStream in_idcol = getActivity().getApplicationContext().getAssets().open("id_colegiado.xml");


            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false);

            //popula os List
            parser.setInput(in_mun, null);
            municipio = parseXML(parser);

            parser.setInput(in_idmun, null);
            id_municipio = parseXML(parser);

            parser.setInput(in_col, null);
            colegiado = parseXML(parser);

            parser.setInput(in_idcol, null);
            id_colegiado = parseXML(parser);

            /*parser.setInput(in_drs, null);
            drs = parseXML(parser);

            parser.setInput(in_iddrs, null);
            id_drs = parseXML(parser);

            parser.setInput(in_reg, null);
            regional = parseXML(parser);

            parser.setInput(in_idreg, null);
            id_regional = parseXML(parser);*/

            addItemsOnLocal(municipio);

        } catch (XmlPullParserException e) {
            e.printStackTrace();
         //   Log.e("ERRO","Erro Pull Parser");
        } catch (IOException e) {
            e.printStackTrace();
          //  Log.e("ERRO","Erro IO");
        }
    }

    public void addItemsOnLocal(List<String> list) {
        ArrayAdapter<String> dados = new ArrayAdapter<String>(getActivity(),
                android.R.layout.simple_spinner_item,list);

        dados.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        etLocal.setAdapter(dados);
    }

    private List<String> parseXML(XmlPullParser parser) throws XmlPullParserException, IOException
    {
        String parc="";
        List<String> generico = new ArrayList<String>();

        int eventType = parser.getEventType();

        while (eventType != XmlPullParser.END_DOCUMENT){
            switch (eventType){
                case XmlPullParser.TEXT:
                    parc = parser.getText().trim();
                    if (!parc.equals("")){
                        generico.add(parc);
                    }
                    break;
            }
            eventType = parser.next();
        }
        return generico;
    }

    public void chamaProcessa(View v){
        String id = "1";
        int pos, nivel=1;

        toast = new MyToast(requireActivity(), Toast.LENGTH_SHORT);

        if (rgTipo.getCheckedRadioButtonId()!=R.id.chkSistema) {
            int checkedId = rgNivel.getCheckedRadioButtonId();

            if(checkedId == R.id.chkColegiado){
                nivel = 2;
                pos = colegiado.indexOf(etLocal.getText().toString());
                if (pos<0){
                    toast.show("É necessário escolher um local para importar.");
                    return;
                }
                id = id_colegiado.get(pos);
            } else {
                nivel = 1;
                pos = municipio.indexOf(etLocal.getText().toString());
                if (pos<0){
                    toast.show("É necessário escolher um local para importar.");
                    return;
                }
                id = id_municipio.get(pos);
            }
        }
        int checkedId = rgTipo.getCheckedRadioButtonId();
        if(checkedId == R.id.chkTerritorio) {
            webUri = baseUrl + "/cadastro/base/" + nivel + "/" + id;
        } else if(checkedId == R.id.chkCadImovel) {
            webUri = baseUrl + "/cadastro/imovel/" + nivel + "/" + id;
        } else if(checkedId == R.id.chkCadNav) {
            //  webUri = "http://200.144.1.23/vigent/sisapi/api/cadastro/area_nav.php?nivel=" + nivel + "&id=" + id;
            webUri = baseUrl + "/cadastro/area_nav/" + nivel + "/" + id;
            if (!etQuant.getText().toString().trim().isEmpty()) {
                webUri += webUri.indexOf('?')> 0 ? "&quant=" + etQuant.getText().toString() : "?quant=" + etQuant.getText().toString();
                //webUri += "&quant=" + etQuant.getText().toString();
            }
            if (!etNome.getText().toString().trim().isEmpty()) {
                webUri += webUri.indexOf('?')> 0 ? "&nome=" + etNome.getText().toString() : "?nome=" + etNome.getText().toString();
            }
        } else {
                webUri = baseUrl + "/sistema/base";
        }


        carregarJson();
    }

    public interface OnFragmentInteractionListener {
        // TODO: Update argument type and name
        void onFragmentInteraction(Uri uri);
    }

    private void carregarJson() {
        LoadingDialog dialog = new LoadingDialog(requireActivity(), "Importando os registros...");
        dialog.show();

        // Configura o Executor para segundo plano e o Handler para a UI Thread
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        // 2. EQUIVALENTE AO doInBackground()
        executor.execute(() -> {
            // Passa o contexto adequado (getActivity() ou getContext())
            Utils util = new Utils(getActivity());
            util.limpar = limpar;

            // Executa a requisição ao servidor em segundo plano
            String result = util.getInformacao(webUri);

            // 3. EQUIVALENTE AO onPostExecute()
            handler.post(() -> {
                // Atualiza a tela com os dados recebidos
                mostraResultado(result);

                // Oculta o diálogo de progresso
                if (dialog.isShowing()) {
                    dialog.dismiss();
                }
            });
        });
    }

    private void mostraResultado(String resultado){
        Fragment rFragment = new RelImportaFragment();
        Bundle data = new Bundle();
        // Setting the index of the currently selected item of mDrawerList
        data.putString("resultado", resultado);

        // Setting the position to the fragment
        rFragment.setArguments(data);

        // Getting reference to the FragmentManager
        FragmentManager fragmentManager = getParentFragmentManager();

        // Creating a fragment transaction
        FragmentTransaction ft = fragmentManager.beginTransaction();

        // Adding a fragment to the fragment transaction
        ft.replace(R.id.content_frame, rFragment);

        // Committing the transaction
        ft.commit();
    }

}
