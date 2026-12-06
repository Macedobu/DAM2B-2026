package cat.institut.dam.contactes

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.AlarmClock
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity


class ContacteDetallActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "extra_id"
        private const val REQUEST_FOTO = 200
    }

    private lateinit var ivFoto: ImageView
    private val filPrincipal = Handler(Looper.getMainLooper())
    private var contacteId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detall)
        Finestres.aplica(this, findViewById(R.id.arrelDetall))

        // Recuperem l'ID rebut per internet i busquem el contacte al repositori
        contacteId = intent.getIntExtra(EXTRA_ID, -1)
        val contacte = ContactesRepository.contacte(contacteId)

        if (contacte == null) {
            Toast.makeText(this, R.string.error_contacte, Toast.LENGTH_LONG).show()
            finish()
            return
        }

        // Connectem les vistes i omplim les dades
        ivFoto = findViewById(R.id.ivFoto)
        val tvNom: TextView = findViewById(R.id.tvNom)
        val tvEmail: TextView = findViewById(R.id.tvEmail)
        val tvTelefon: TextView = findViewById(R.id.tvTelefon)
        val tvAdreca: TextView = findViewById(R.id.tvAdreca)
        val tvWeb: TextView = findViewById(R.id.tvWeb)
        val chkFavorit: CheckBox = findViewById(R.id.chkFavorit)

        tvNom.text = contacte.nom
        tvEmail.text = contacte.email
        tvTelefon.text = contacte.telefon
        tvAdreca.text = contacte.adrecaCompleta
        tvWeb.text = contacte.web

        // Estat de favorit sincronitzat amb el repositori
        chkFavorit.isChecked = ContactesRepository.esFavorit(contacte.id)
        chkFavorit.setOnCheckedChangeListener { _, _ ->
            ContactesRepository.alternaFavorit(contacte.id)
        }

        // Càrrega de la imatge (local o de la xarxa)
        carregaImatge(contacte)

        findViewById<Button>(R.id.btnTrucar).setOnClickListener {
            val intentTrucar = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contacte.telefon}"))
            obreIntentSegur(intentTrucar)
        }

        findViewById<Button>(R.id.btnCorreu).setOnClickListener {
            val intentCorreu= Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${contacte.email}"))
            obreIntentSegur(intentCorreu)
        }

        findViewById<Button>(R.id.btnMapa).setOnClickListener {
            val etiqueta = Uri.encode(contacte.nom)
            val uriMapa = Uri.parse(
                "geo:${contacte.latitud},${contacte.longitud}" +
                "?q=${contacte.latitud},${contacte.longitud}($etiqueta)"
            )
            val intentMapa = Intent(Intent.ACTION_VIEW, uriMapa)
            obreIntentSegur(intentMapa)
        }

        findViewById<Button>(R.id.btnWeb).setOnClickListener {
            var web = contacte.web.trim()
            if (!web.startsWith("http://") && !web.startsWith("https://")) {
                web = "https://$web"
            }
            val intentWeb = Intent(Intent.ACTION_VIEW, Uri.parse(web))
            obreIntentSegur(intentWeb)
        }

        findViewById<Button>(R.id.btnAlarma).setOnClickListener {
            val intentAlarma = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                putExtra(AlarmClock.EXTRA_HOUR, 9)
                putExtra(AlarmClock.EXTRA_MINUTES, 0)
                putExtra(AlarmClock.EXTRA_MESSAGE, getString(R.string.alarma_missatge, contacte.nom))
            }
            obreIntentSegur(intentAlarma)
        }

        findViewById<Button>(R.id.btnGaleria).setOnClickListener {
            val intentGaleria = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/*"
                addFlags(
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
                )
            }
            obreIntentSegurPerResultat(intentGaleria, REQUEST_FOTO)
        }
    }
    private fun carregaImatge(contacte: Contacte) {
        // Primer mirem si l'usuari ja havia triat una foto de la galeria en aquesta sessió
        val fotoGuardada = ContactesRepository.foto(contacte.id)
        if (fotoGuardada != null) {
            ivFoto.setImageURI(fotoGuardada)
            return
        }

        // Si no n'hi ha, posem la icona per defecte i baixem l'avatar en un fil secundari
        ivFoto.setImageResource(R.drawable.ic_contacte)
        Thread {
            val bitmap = ContactesService.baixaImatge(contacte.urlAvatar)
            if (bitmap != null) {
                filPrincipal.post {
                    ivFoto.setImageBitmap(bitmap)
                }
            }
        }.start()
    }

    private fun obreIntentSegur(intent: Intent) {
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.error_app_no_disponible, Toast.LENGTH_LONG).show()
        } catch (e: SecurityException) {
            Toast.makeText(this, R.string.error_app_no_disponible, Toast.LENGTH_LONG).show()
        }
    }

    private fun obreIntentSegurPerResultat(intent: Intent, requestCode: Int) {
        try {
            @Suppress("DEPRECATION")
            startActivityForResult(intent, requestCode)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.error_app_no_disponible, Toast.LENGTH_LONG).show()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_FOTO || resultCode != RESULT_OK) return
        val uri = data?.data ?: return

        try {
            contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (e: SecurityException) {
            // Alguns selectors d'imatges no permeten permís persistent; continuem igual
        }

        ContactesRepository.desaFoto(contacteId, uri)
        ivFoto.setImageURI(uri)
    }
}